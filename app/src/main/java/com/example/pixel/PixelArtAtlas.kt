package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import com.example.model.CharacterAppearance
import com.example.model.Direction
import com.example.model.ElementType
import com.example.model.EnemyAnimState
import com.example.model.GameItem
import com.example.model.HairColor
import com.example.model.HeroPath
import com.example.model.NpcRace
import com.example.model.PlayerAnimState
import com.example.model.SkillTier
import com.example.model.SkinTone
import com.example.model.TileType
import com.example.model.TimePhase
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe memory cache for all 16-bit pixel art sprites, tiles, VFX, HUD frames, and item icons.
 * Every bitmap is rendered natively and drawn with FilterQuality.None.
 */
object PixelArtAtlas {
    private val playerCache = ConcurrentHashMap<String, ImageBitmap>()
    private val npcCache = ConcurrentHashMap<String, ImageBitmap>()
    private val monsterCache = ConcurrentHashMap<String, ImageBitmap>()
    private val tileCache = ConcurrentHashMap<String, ImageBitmap>()
    private val vfxCache = ConcurrentHashMap<String, ImageBitmap>()
    private val itemCache = ConcurrentHashMap<String, ImageBitmap>()
    private val hudFrameCache = ConcurrentHashMap<String, ImageBitmap>()
    private val hudIconCache = ConcurrentHashMap<String, ImageBitmap>()
    private val skillIconCache = ConcurrentHashMap<String, ImageBitmap>()
    private val portraitCache = ConcurrentHashMap<String, ImageBitmap>()
    private val timeIconCache = ConcurrentHashMap<TimePhase, ImageBitmap>()
    private val mountedCache = ConcurrentHashMap<String, ImageBitmap>()

    fun getPlayerSprite(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        dir: Direction,
        anim: PlayerAnimState,
        frame: Int,
        appearance: CharacterAppearance = CharacterAppearance()
    ): ImageBitmap {
        val f = frame % anim.frameCount.coerceAtLeast(1)
        val key = "${path.id}_${skin.id}_${hair.id}_${appearance.cacheKey()}_${dir.id}_${anim.name}_$f"
        return playerCache.getOrPut(key) {
            PixelEntitySprites.drawPlayer(path, skin, hair, dir, anim, f, appearance)
        }
    }

    fun getNpcSprite(npcId: String, frame: Int, race: NpcRace = NpcRace.HUMAN): ImageBitmap {
        val f = frame % 4
        val key = "${npcId}_${race.id}_$f"
        return npcCache.getOrPut(key) {
            PixelEntitySprites.drawNpc(npcId, f, race)
        }
    }

    fun getMountedHeroSprite(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        frame: Int,
        appearance: CharacterAppearance = CharacterAppearance()
    ): ImageBitmap {
        val f = ((frame % 4) + 4) % 4
        val key = "${path.id}_${skin.id}_${hair.id}_${appearance.cacheKey()}_$f"
        return mountedCache.getOrPut(key) {
            PixelEntitySprites.drawMountedHero(path, skin, hair, f, appearance)
        }
    }

    fun getMonsterSprite(
        monsterId: String,
        frame: Int,
        bossPhase: Int = 1,
        animState: EnemyAnimState = EnemyAnimState.IDLE,
        facing: Direction = Direction.DOWN
    ): ImageBitmap {
        val f = ((frame % animState.frameCount) + animState.frameCount) % animState.frameCount
        val dirKey = if (facing == Direction.LEFT) "L" else if (facing == Direction.RIGHT) "R" else if (facing == Direction.UP) "U" else "D"
        val key = "${monsterId}_${bossPhase}_${animState.name}_${dirKey}_$f"
        return monsterCache.getOrPut(key) {
            PixelEntitySprites.drawMonster(monsterId, f, bossPhase, animState, facing)
        }
    }

    fun getTile(type: TileType, variant: Int): ImageBitmap {
        val v = ((variant % 6) + 6) % 6
        val key = "${type.name}_$v"
        return tileCache.getOrPut(key) {
            PixelWorldAndItems.drawTile(type, v)
        }
    }

    fun getVfx(type: String, frame: Int, dir: Direction = Direction.DOWN): ImageBitmap {
        val f = ((frame % 4) + 4) % 4
        val key = "${type}_${dir.id}_$f"
        return vfxCache.getOrPut(key) {
            PixelWorldAndItems.drawVfx(type, f, dir)
        }
    }

    fun getItemIcon(item: GameItem): ImageBitmap {
        return itemCache.getOrPut(item.id) {
            PixelWorldAndItems.drawItemIcon(item)
        }
    }

    fun getRoundFrame(style: HudFrameStyle, tierColorArgb: Int? = null): ImageBitmap {
        val key = "${style.name}_${tierColorArgb ?: 0}"
        return hudFrameCache.getOrPut(key) {
            PixelHudSprites.drawRoundFrame(style, tierColorArgb)
        }
    }

    fun getHudIcon(iconId: String): ImageBitmap {
        return hudIconCache.getOrPut(iconId) {
            PixelHudSprites.drawHudIcon(iconId)
        }
    }

    fun getSkillIcon(skillId: String, element: ElementType, tier: SkillTier): ImageBitmap {
        val key = "${skillId}_${element.name}_${tier.name}"
        return skillIconCache.getOrPut(key) {
            PixelHudSprites.drawSkillIcon(skillId, element, tier)
        }
    }

    fun getHeroPortrait(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        appearance: CharacterAppearance = CharacterAppearance()
    ): ImageBitmap {
        val key = "${path.id}_${skin.id}_${hair.id}_${appearance.cacheKey()}"
        return portraitCache.getOrPut(key) {
            PixelHudSprites.drawHeroPortrait(path, skin, hair, appearance)
        }
    }

    fun getTimeIcon(phase: TimePhase): ImageBitmap {
        return timeIconCache.getOrPut(phase) {
            PixelHudSprites.drawTimeIcon(phase)
        }
    }

    fun skillTierFrameArgb(tier: SkillTier): Int = tier.color.toArgb()
}
