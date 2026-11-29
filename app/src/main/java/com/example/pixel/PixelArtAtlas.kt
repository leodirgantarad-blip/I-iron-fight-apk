package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.Direction
import com.example.model.GameItem
import com.example.model.HairColor
import com.example.model.HeroPath
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.model.TileType
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe memory cache for all 16-bit pixel art sprites, tiles, VFX, and item icons.
 * Every bitmap is rendered natively and drawn with FilterQuality.None.
 */
object PixelArtAtlas {
    private val playerCache = ConcurrentHashMap<String, ImageBitmap>()
    private val npcCache = ConcurrentHashMap<String, ImageBitmap>()
    private val monsterCache = ConcurrentHashMap<String, ImageBitmap>()
    private val tileCache = ConcurrentHashMap<String, ImageBitmap>()
    private val vfxCache = ConcurrentHashMap<String, ImageBitmap>()
    private val itemCache = ConcurrentHashMap<String, ImageBitmap>()

    fun getPlayerSprite(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        dir: Direction,
        anim: PlayerAnimState,
        frame: Int
    ): ImageBitmap {
        val f = frame % anim.frameCount.coerceAtLeast(1)
        val key = "${path.id}_${skin.id}_${hair.id}_${dir.id}_${anim.name}_$f"
        return playerCache.getOrPut(key) {
            PixelEntitySprites.drawPlayer(path, skin, hair, dir, anim, f)
        }
    }

    fun getNpcSprite(npcId: String, frame: Int): ImageBitmap {
        val f = frame % 4
        val key = "${npcId}_$f"
        return npcCache.getOrPut(key) {
            PixelEntitySprites.drawNpc(npcId, f)
        }
    }

    fun getMonsterSprite(monsterId: String, frame: Int, bossPhase: Int = 1): ImageBitmap {
        val f = frame % 4
        val key = "${monsterId}_${bossPhase}_$f"
        return monsterCache.getOrPut(key) {
            PixelEntitySprites.drawMonster(monsterId, f, bossPhase)
        }
    }

    fun getTile(type: TileType, variant: Int): ImageBitmap {
        val v = variant % 4
        val key = "${type.name}_$v"
        return tileCache.getOrPut(key) {
            PixelWorldAndItems.drawTile(type, v)
        }
    }

    fun getVfx(type: String, frame: Int): ImageBitmap {
        val f = frame % 4
        val key = "${type}_$f"
        return vfxCache.getOrPut(key) {
            PixelWorldAndItems.drawVfx(type, f)
        }
    }

    fun getItemIcon(item: GameItem): ImageBitmap {
        return itemCache.getOrPut(item.id) {
            PixelWorldAndItems.drawItemIcon(item)
        }
    }
}
