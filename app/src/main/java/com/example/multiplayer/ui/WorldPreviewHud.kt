package com.example.multiplayer.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.Direction
import com.example.model.HairColor
import com.example.model.HeroPath
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.model.TileType
import com.example.multiplayer.world.WorldZoneDef
import com.example.pixel.HudFrameStyle
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelRoundSpriteButton
import com.example.ui.components.PixelSpriteView
import com.example.ui.components.PixelStatBar
import com.example.ui.theme.*
import kotlin.math.roundToInt

// Mock data HUD preview (tidak terhubung ke state game).
private const val MOCK_HP = 100
private const val MOCK_HP_MAX = 100
private const val MOCK_MP = 30
private const val MOCK_MP_MAX = 30
private const val MOCK_STA = 100
private const val MOCK_STA_MAX = 100
private const val MOCK_GOLD = 0
private const val MOCK_LEVEL = 1

/** Tombol BACK bulat (kiri-atas), portrait, level, bar HP/MP/ST, dan pill gold. */
@Composable
internal fun WorldPreviewTopLeft(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val portrait = remember {
        PixelArtAtlas.getPlayerSprite(
            path = HeroPath.SWORD,
            skin = SkinTone.SKIN_1,
            hair = HairColor.BROWN,
            dir = Direction.DOWN,
            anim = PlayerAnimState.IDLE,
            frame = 0
        )
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFF282018), CircleShape)
                .border(2.dp, UiGold, CircleShape)
                .clickable(onClick = onBack)
                .testTag("wp_back"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = UiGold,
                modifier = Modifier.size(22.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(48.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF231C14))
                        .border(2.dp, UiGold),
                    contentAlignment = Alignment.Center
                ) {
                    PixelSpriteView(
                        bitmap = portrait,
                        contentDescription = "Pemain",
                        modifier = Modifier.size(40.dp)
                    )
                }
                Text(
                    text = "$MOCK_LEVEL",
                    style = MaterialTheme.typography.labelSmall,
                    color = UiGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .background(Color(0xFF282018), CircleShape)
                        .border(1.5.dp, UiGold, CircleShape)
                        .padding(horizontal = 6.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PixelStatBar("HP", MOCK_HP, MOCK_HP_MAX, HpRedFill, HpRedBright, 160.dp, 15.dp)
                PixelStatBar("MP", MOCK_MP, MOCK_MP_MAX, MpBlueFill, MpBlueBright, 160.dp, 14.dp)
                PixelStatBar("ST", MOCK_STA, MOCK_STA_MAX, StaYellowFill, StaYellowShadow, 128.dp, 12.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .background(Color.Black)
                        .border(1.5.dp, UiGold)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    PixelSpriteView(PixelArtAtlas.getHudIcon("coin"), null, Modifier.size(14.dp))
                    Text(
                        text = "$MOCK_GOLD G",
                        style = MaterialTheme.typography.labelSmall,
                        color = LightningLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/** Warna minimap per tile (sederhana, bukan sprite). */
internal fun minimapColor(t: TileType): Int = when (t) {
    TileType.WATER, TileType.SHORELINE_WATER, TileType.OASIS -> 0xFF2E6FB0.toInt()
    TileType.WOODEN_DOCK, TileType.BRIDGE -> 0xFFA07042.toInt()
    TileType.DIRT_PATH, TileType.STONE_PATH, TileType.CITY_PLAZA -> 0xFF8C6239.toInt()
    TileType.TREE -> 0xFF2B5A2A.toInt()
    TileType.FOREST_FLOOR -> 0xFF31522B.toInt()
    TileType.ROCK, TileType.FENCE, TileType.CITY_BRICK, TileType.DUNGEON_WALL, TileType.MAGIC_PILLAR -> 0xFF6E6A62.toInt()
    TileType.HOUSE_ROOF -> 0xFF8B2E2E.toInt()
    TileType.HOUSE_WALL -> 0xFFC9B08A.toInt()
    TileType.HOUSE_DOOR -> 0xFFE07A2A.toInt()
    TileType.MARKET_STALL -> 0xFFB0802A.toInt()
    TileType.SAND, TileType.DUNE, TileType.BEACH_SAND -> 0xFFDCC38A.toInt()
    TileType.DUNGEON_FLOOR, TileType.INTERIOR_FLOOR -> 0xFF3A3530.toInt()
    TileType.TORCH -> 0xFFFFB347.toInt()
    TileType.PORTAL -> 0xFF8A4FD0.toInt()
    TileType.CHEST_CLOSED -> 0xFFC79A2A.toInt()
    else -> 0xFF4A6B42.toInt()
}

/** Satu bitmap minimap per zona, dibangun sekali (1 px per tile). */
internal fun buildMinimapBitmap(zone: WorldZoneDef): ImageBitmap {
    val w = zone.width
    val h = zone.height
    val px = IntArray(w * h)
    for (ty in 0 until h) {
        for (tx in 0 until w) {
            px[ty * w + tx] = minimapColor(zone.tiles[ty][tx])
        }
    }
    return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
}

/** Minimap 100dp (kanan-atas): tilemap downsample, dot pemain putih, dot portal ungu, label koordinat. */
@Composable
internal fun WorldMinimap(zone: WorldZoneDef, playerX: Float, playerY: Float, modifier: Modifier = Modifier) {
    val bmp = remember(zone.id) { buildMinimapBitmap(zone) }
    Column(modifier = modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color(0xFF231C14))
                .border(2.dp, UiGold)
                .padding(4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                    filterQuality = FilterQuality.None
                )
                val dotR = 1.5.dp.toPx()
                for (p in zone.portals) {
                    val ox = (p.portalX + 0.5f) / zone.width * size.width
                    val oy = (p.portalY + 0.5f) / zone.height * size.height
                    drawCircle(color = Color(0xFFB98CFF), radius = dotR, center = Offset(ox, oy))
                }
                val px = playerX / zone.width * size.width
                val py = playerY / zone.height * size.height
                drawCircle(color = Color.White, radius = dotR, center = Offset(px, py))
            }
        }
        Text(
            text = "${playerX.toInt()},${playerY.toInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = UiCream,
            modifier = Modifier
                .background(UiShadow.copy(alpha = 0.85f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

/** Tombol menu placeholder (no-op): pause, bag, quest, chat. */
@Composable
internal fun WorldPreviewMenu(modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PixelRoundSpriteButton(
            iconBitmap = PixelArtAtlas.getHudIcon("pause"),
            contentDescription = "Pause",
            onClick = {},
            frameStyle = HudFrameStyle.STEEL,
            size = 44.dp,
            iconSize = 22.dp,
            testTagName = "wp_menu_pause"
        )
        PixelRoundSpriteButton(
            iconBitmap = PixelArtAtlas.getHudIcon("bag"),
            contentDescription = "Inventory",
            onClick = {},
            frameStyle = HudFrameStyle.WOOD,
            size = 44.dp,
            iconSize = 22.dp,
            testTagName = "wp_menu_inventory"
        )
        PixelRoundSpriteButton(
            iconBitmap = PixelArtAtlas.getHudIcon("quest"),
            contentDescription = "Quest",
            onClick = {},
            frameStyle = HudFrameStyle.GOLD,
            size = 44.dp,
            iconSize = 22.dp,
            testTagName = "wp_menu_quest"
        )
        PixelRoundSpriteButton(
            iconBitmap = PixelArtAtlas.getHudIcon("chat"),
            contentDescription = "Chat",
            onClick = {},
            frameStyle = HudFrameStyle.BRONZE,
            size = 44.dp,
            iconSize = 22.dp,
            testTagName = "wp_menu_chat"
        )
    }
}

/** 4 slot skill hitam berborder emas (2x2) + tombol attack bronze 64dp. Tanpa combat. */
@Composable
internal fun WorldPreviewSkillsAndAttack(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WorldPreviewSkillSlot(0)
                WorldPreviewSkillSlot(1)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WorldPreviewSkillSlot(2)
                WorldPreviewSkillSlot(3)
            }
        }
        PixelRoundSpriteButton(
            iconBitmap = PixelArtAtlas.getHudIcon("attack_sword"),
            contentDescription = "Attack",
            onClick = {},
            frameStyle = HudFrameStyle.BRONZE,
            size = 64.dp,
            iconSize = 34.dp,
            testTagName = "wp_attack"
        )
    }
}

@Composable
private fun WorldPreviewSkillSlot(index: Int) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(Color.Black)
            .border(2.dp, UiGold)
            .testTag("wp_skill_$index")
    )
}
