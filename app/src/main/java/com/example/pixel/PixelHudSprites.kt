package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.CharacterAppearance
import com.example.model.CharacterGender
import com.example.model.ElementType
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.HeroAccessory
import com.example.model.HeroPath
import com.example.model.OutfitStyle
import com.example.model.SkillTier
import com.example.model.SkinTone
import com.example.model.TimePhase
import com.example.pixel.PixelGrid.Companion.BLUE_DARK
import com.example.pixel.PixelGrid.Companion.BLUE_LIGHT
import com.example.pixel.PixelGrid.Companion.BLUE_MID
import com.example.pixel.PixelGrid.Companion.BROWN_DARK
import com.example.pixel.PixelGrid.Companion.BROWN_LIGHT
import com.example.pixel.PixelGrid.Companion.BROWN_MID
import com.example.pixel.PixelGrid.Companion.CHARCOAL_ARMOR
import com.example.pixel.PixelGrid.Companion.CHARCOAL_DARK
import com.example.pixel.PixelGrid.Companion.CREAM
import com.example.pixel.PixelGrid.Companion.CRIMSON_DARK
import com.example.pixel.PixelGrid.Companion.CRIMSON_LIGHT
import com.example.pixel.PixelGrid.Companion.CRIMSON_MID
import com.example.pixel.PixelGrid.Companion.DARK_LIGHT
import com.example.pixel.PixelGrid.Companion.DARK_MID
import com.example.pixel.PixelGrid.Companion.DARK_SHADOW
import com.example.pixel.PixelGrid.Companion.EARTH_DARK
import com.example.pixel.PixelGrid.Companion.EARTH_LIGHT
import com.example.pixel.PixelGrid.Companion.EARTH_MID
import com.example.pixel.PixelGrid.Companion.FIRE_DARK
import com.example.pixel.PixelGrid.Companion.FIRE_LIGHT
import com.example.pixel.PixelGrid.Companion.FIRE_MID
import com.example.pixel.PixelGrid.Companion.GOLD_DARK
import com.example.pixel.PixelGrid.Companion.GOLD_LIGHT
import com.example.pixel.PixelGrid.Companion.GOLD_MID
import com.example.pixel.PixelGrid.Companion.GREEN_DARK
import com.example.pixel.PixelGrid.Companion.GREEN_LIGHT
import com.example.pixel.PixelGrid.Companion.GREEN_MID
import com.example.pixel.PixelGrid.Companion.LIGHTNING_DARK
import com.example.pixel.PixelGrid.Companion.LIGHTNING_LIGHT
import com.example.pixel.PixelGrid.Companion.LIGHTNING_MID
import com.example.pixel.PixelGrid.Companion.MAGENTA_STRAP
import com.example.pixel.PixelGrid.Companion.MINT_LIGHT
import com.example.pixel.PixelGrid.Companion.OUTLINE
import com.example.pixel.PixelGrid.Companion.STEEL_DARK
import com.example.pixel.PixelGrid.Companion.STEEL_LIGHT
import com.example.pixel.PixelGrid.Companion.STEEL_MID
import com.example.pixel.PixelGrid.Companion.WATER_HIGHLIGHT
import com.example.pixel.PixelGrid.Companion.WHITE
import kotlin.math.abs

enum class HudFrameStyle {
    GOLD,
    STEEL,
    BRONZE,
    WOOD
}

/**
 * Generates custom 16-bit nearest-neighbor RPG HUD sprites matching Reference R3:
 * circular metallic/wooden frames, hero portrait, skill emblems, and HUD action icons.
 * Zero emojis, zero anti-aliasing blur.
 */
internal object PixelHudSprites {

    fun drawRoundFrame(style: HudFrameStyle, tierColor: Int? = null): ImageBitmap {
        val size = 48
        val g = PixelGrid(size, size)
        val cx = 24
        val cy = 24

        val (rimLight, rimMid, rimDark, coreBg) = when (style) {
            HudFrameStyle.GOLD -> listOf(GOLD_LIGHT, GOLD_MID, GOLD_DARK, 0xFF3E1818.toInt())
            HudFrameStyle.STEEL -> listOf(STEEL_LIGHT, STEEL_MID, STEEL_DARK, CHARCOAL_DARK)
            HudFrameStyle.BRONZE -> listOf(EARTH_LIGHT, 0xFFB8783A.toInt(), BROWN_DARK, 0xFF281A12.toInt())
            HudFrameStyle.WOOD -> listOf(BROWN_LIGHT, BROWN_MID, BROWN_DARK, 0xFF24160C.toInt())
        }
        val activeMid = tierColor ?: rimMid

        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = x - cx
                val dy = y - cy
                val d2 = dx * dx + dy * dy
                when {
                    d2 in 505..576 -> g.px(x, y, OUTLINE)
                    d2 in 342..504 -> {
                        val col = when {
                            dx + dy < -14 -> rimLight
                            dx + dy > 14 -> rimDark
                            else -> activeMid
                        }
                        g.px(x, y, col)
                    }
                    d2 in 289..341 -> g.px(x, y, OUTLINE)
                    d2 < 289 -> {
                        val inner = if (dy < -8) CHARCOAL_ARMOR else coreBg
                        g.px(x, y, inner)
                    }
                }
            }
        }
        // 4 cardinal metallic rivets on rim
        for ((rx, ry) in listOf(24 to 4, 24 to 43, 4 to 24, 43 to 24)) {
            g.rect(rx - 1, ry - 1, 3, 3, rimLight)
            g.px(rx + 1, ry + 1, OUTLINE)
        }
        return g.toImageBitmap()
    }

    fun drawHeroPortrait(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        appearance: CharacterAppearance = CharacterAppearance()
    ): ImageBitmap {
        val g = PixelGrid(32, 32)
        // Warm RPG vignette backdrop
        g.rect(0, 0, 32, 32, CHARCOAL_DARK)
        g.ellipse(16, 16, 13, 13, 0xFF2E2218.toInt())

        val (armorLight, armorMid, armorDark) = if (appearance.outfitStyle != OutfitStyle.DEFAULT) {
            Triple(appearance.outfitStyle.lightHex, appearance.outfitStyle.midHex, appearance.outfitStyle.darkHex)
        } else {
            when (path) {
                HeroPath.SWORD -> Triple(CRIMSON_LIGHT, CRIMSON_MID, CRIMSON_DARK)
                HeroPath.MAGIC -> Triple(BLUE_LIGHT, BLUE_MID, BLUE_DARK)
                HeroPath.SUPPORT -> Triple(GREEN_LIGHT, GREEN_MID, GREEN_DARK)
                HeroPath.ASSASSIN -> Triple(DARK_LIGHT, CHARCOAL_ARMOR, DARK_SHADOW)
                HeroPath.ARCHER -> Triple(GREEN_LIGHT, GREEN_MID, EARTH_DARK)
                HeroPath.BANDIT -> Triple(FIRE_MID, BROWN_MID, CRIMSON_DARK)
                HeroPath.ROYAL_GUARD -> Triple(STEEL_LIGHT, GOLD_MID, STEEL_DARK)
            }
        }
        val isFemale = appearance.gender == CharacterGender.FEMALE

        // Cape collar behind shoulders
        if (appearance.accessory == HeroAccessory.CAPE) {
            val capeCol = if (armorMid == CRIMSON_MID) BLUE_DARK else CRIMSON_MID
            g.rect(4, 21, 24, 11, capeCol)
        }

        // Shoulders & armor/tunic
        g.shadedRect(6, 22, 20, 10, armorLight, armorMid, armorDark)
        if (appearance.accessory == HeroAccessory.SHOULDER_GUARD ||
            (appearance.accessory == HeroAccessory.NONE && path == HeroPath.ROYAL_GUARD)
        ) {
            g.shadedEllipse(7, 23, 4, 3, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
            g.shadedEllipse(25, 23, 4, 3, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
        }
        if (appearance.accessory == HeroAccessory.SCARF) {
            g.rect(8, 20, 16, 4, CRIMSON_MID)
            g.rect(10, 21, 12, 2, CRIMSON_LIGHT)
        }
        g.rect(14, 21, 4, 4, skin.shadow)

        // Long / braided hair back locks behind ears
        if (appearance.hairStyle == HairStyle.LONG || appearance.hairStyle == HairStyle.BRAIDED) {
            g.rect(7, 11, 3, 13, hair.shadow)
            g.rect(22, 11, 3, 13, hair.shadow)
            if (appearance.hairStyle == HairStyle.BRAIDED) {
                g.rect(7, 21, 3, 2, GOLD_MID)
                g.rect(22, 21, 3, 2, GOLD_MID)
            }
        } else if (appearance.hairStyle == HairStyle.PONYTAIL) {
            g.rect(21, 10, 4, 12, hair.shadow)
            g.rect(21, 9, 2, 2, GOLD_MID)
        }

        // Head
        g.shadedEllipse(16, 14, 7, 8, skin.light, skin.mid, skin.shadow)
        // Crisp eyes
        g.rect(12, 14, 2, 3, OUTLINE); g.px(12, 14, WHITE)
        g.rect(18, 14, 2, 3, OUTLINE); g.px(18, 14, WHITE)
        if (isFemale) {
            g.px(11, 14, OUTLINE); g.px(20, 14, OUTLINE)
            g.px(11, 17, CRIMSON_LIGHT); g.px(20, 17, CRIMSON_LIGHT)
        }
        // Determined brow & mouth
        g.rect(11, 12, 4, 1, hair.shadow)
        g.rect(17, 12, 4, 1, hair.shadow)
        g.rect(14, 19, 4, 1, skin.shadow)

        // Hair crown + bangs by HairStyle
        when (appearance.hairStyle) {
            HairStyle.SPIKY -> {
                g.shadedEllipse(16, 8, 8, 4, hair.light, hair.light, hair.shadow)
                g.triangle(9, 8, 11, 2, 14, 7, hair.light)
                g.triangle(14, 7, 16, 1, 19, 7, hair.light)
                g.triangle(18, 7, 21, 2, 23, 8, hair.shadow)
            }
            else -> {
                g.shadedEllipse(16, 8, 8, 5, hair.light, hair.light, hair.shadow)
                g.rect(9, 9, 2, 7, hair.shadow)
                g.rect(21, 9, 2, 7, hair.shadow)
                g.triangle(12, 8, 15, 13, 17, 9, hair.light)
                g.triangle(17, 8, 19, 12, 21, 9, hair.shadow)
            }
        }

        // Glasses accessory
        if (appearance.accessory == HeroAccessory.GLASSES) {
            g.rect(10, 13, 5, 4, STEEL_LIGHT)
            g.rect(17, 13, 5, 4, STEEL_LIGHT)
            g.rect(11, 14, 3, 2, WATER_HIGHLIGHT)
            g.rect(18, 14, 3, 2, WATER_HIGHLIGHT)
            g.rect(15, 14, 2, 1, OUTLINE)
        }

        // Headband / circlet (explicit Headband overrides path emblem; otherwise subtle path trim)
        if (appearance.accessory == HeroAccessory.HEADBAND) {
            g.rect(10, 8, 12, 2, GOLD_LIGHT)
            g.px(16, 8, WATER_HIGHLIGHT)
        } else if (appearance.accessory == HeroAccessory.NONE) {
            when (path) {
                HeroPath.SWORD -> g.rect(10, 8, 12, 2, GOLD_MID)
                HeroPath.MAGIC -> {
                    g.rect(10, 8, 12, 2, BLUE_LIGHT)
                    g.px(16, 8, WATER_HIGHLIGHT)
                }
                HeroPath.SUPPORT -> {
                    g.rect(10, 8, 12, 2, GOLD_LIGHT)
                    g.px(16, 8, MINT_LIGHT)
                }
                HeroPath.ASSASSIN -> g.rect(10, 17, 12, 3, DARK_SHADOW)
                HeroPath.ARCHER -> g.rect(10, 8, 12, 2, GREEN_LIGHT)
                HeroPath.BANDIT -> g.rect(10, 8, 12, 2, CRIMSON_MID)
                HeroPath.ROYAL_GUARD -> {
                    g.rect(10, 7, 12, 3, STEEL_LIGHT)
                    g.px(16, 7, GOLD_LIGHT)
                }
            }
        }
        g.addOutline()
        return g.toImageBitmap()
    }

    fun drawHudIcon(iconId: String): ImageBitmap {
        val g = PixelGrid(24, 24)
        when (iconId) {
            "pause" -> {
                g.shadedRect(6, 5, 4, 14, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.shadedRect(14, 5, 4, 14, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
            }
            "bag" -> {
                g.shadedEllipse(12, 14, 7, 6, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                g.shadedRect(7, 7, 10, 5, EARTH_MID, BROWN_MID, BROWN_DARK)
                g.rect(10, 5, 4, 2, BROWN_DARK)
                g.rect(11, 11, 2, 3, GOLD_LIGHT)
            }
            "skills" -> {
                // Glowing arcane rune crystal & tome
                g.shadedRect(5, 5, 14, 14, BLUE_DARK, DARK_MID, DARK_SHADOW)
                g.rect(7, 7, 10, 10, CREAM)
                g.triangle(12, 7, 9, 12, 15, 12, BLUE_LIGHT)
                g.triangle(12, 17, 9, 12, 15, 12, BLUE_MID)
                g.px(12, 12, WHITE)
            }
            "craft" -> {
                // Blacksmith hammer + anvil bar
                g.thickLine(6, 18, 16, 8, 1, BROWN_MID)
                g.shadedRect(12, 4, 7, 5, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
                g.shadedRect(5, 15, 14, 4, STEEL_MID, STEEL_DARK, CHARCOAL_DARK)
            }
            "chat" -> {
                // Parchment speech bubble
                g.shadedEllipse(12, 11, 8, 6, WHITE, CREAM, EARTH_LIGHT)
                g.triangle(8, 15, 6, 20, 12, 16, CREAM)
                g.rect(8, 10, 2, 2, BROWN_DARK)
                g.rect(11, 10, 2, 2, BROWN_DARK)
                g.rect(14, 10, 2, 2, BROWN_DARK)
            }
            "potion" -> {
                // Ruby glass flask
                g.rect(10, 3, 4, 3, EARTH_MID)
                g.rect(9, 6, 6, 3, STEEL_LIGHT)
                g.shadedEllipse(12, 14, 6, 6, CRIMSON_LIGHT, CRIMSON_MID, CRIMSON_DARK)
                g.ellipse(10, 12, 2, 2, FIRE_LIGHT)
                g.px(9, 11, WHITE)
            }
            "dodge" -> {
                // Winged sprint boot + wind lines
                g.line(3, 9, 8, 9, GOLD_LIGHT)
                g.line(2, 13, 7, 13, BLUE_LIGHT)
                g.shadedRect(10, 7, 5, 8, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                g.shadedRect(10, 14, 10, 4, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
                g.triangle(8, 8, 13, 5, 13, 11, WHITE)
            }
            "attack_sword" -> {
                // Crisp broadsword diagonal
                g.thickLine(5, 19, 18, 6, 2, STEEL_LIGHT)
                g.line(6, 18, 18, 6, WHITE)
                g.thickLine(6, 13, 11, 18, 1, GOLD_MID)
                g.rect(4, 17, 3, 3, BROWN_DARK)
                g.px(18, 6, WHITE)
            }
            "attack_staff" -> {
                g.thickLine(5, 19, 15, 9, 1, BROWN_MID)
                g.shadedEllipse(16, 7, 4, 4, FIRE_LIGHT, FIRE_MID, CRIMSON_DARK)
                g.px(15, 6, WHITE)
            }
            "attack_bow" -> {
                g.thickLine(7, 4, 16, 12, 1, BROWN_MID)
                g.thickLine(16, 12, 7, 20, 1, BROWN_MID)
                g.line(7, 5, 7, 19, CREAM)
                g.line(6, 12, 19, 12, WHITE)
                g.triangle(16, 9, 21, 12, 16, 15, GREEN_LIGHT)
            }
            "attack_dagger" -> {
                g.thickLine(5, 18, 15, 8, 1, DARK_LIGHT)
                g.thickLine(9, 19, 19, 9, 1, STEEL_LIGHT)
                g.px(15, 8, WHITE); g.px(19, 9, WHITE)
                g.rect(4, 17, 3, 2, GOLD_MID); g.rect(8, 18, 3, 2, CRIMSON_MID)
            }
            "attack_shield" -> {
                g.shadedRect(6, 5, 12, 11, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
                g.triangle(6, 16, 12, 21, 18, 16, STEEL_DARK)
                g.rect(11, 7, 2, 10, GOLD_LIGHT)
                g.rect(8, 10, 8, 2, GOLD_MID)
            }
            "horse_ride" -> {
                g.shadedEllipse(11, 14, 6, 4, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
                g.shadedRect(14, 7, 5, 7, BROWN_MID, BROWN_DARK, OUTLINE)
                g.rect(17, 7, 4, 3, BROWN_LIGHT)
                g.rect(8, 10, 6, 3, GOLD_MID)
                g.rect(7, 18, 2, 3, BROWN_DARK); g.rect(14, 18, 2, 3, BROWN_DARK)
            }
            "interact" -> {
                // Gleaming key-hand / parchment crest
                g.shadedEllipse(9, 10, 4, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.ellipse(9, 10, 2, 2, CHARCOAL_DARK)
                g.rect(12, 9, 8, 3, GOLD_MID)
                g.rect(16, 12, 2, 3, GOLD_DARK)
                g.rect(19, 12, 2, 4, GOLD_LIGHT)
            }
            "quest" -> {
                g.shadedRect(6, 4, 12, 16, WHITE, CREAM, EARTH_LIGHT)
                g.rect(8, 7, 8, 2, BROWN_MID)
                g.rect(8, 11, 6, 2, BROWN_MID)
                g.ellipse(15, 16, 3, 3, CRIMSON_LIGHT)
            }
            "chevron_down" -> {
                g.thickLine(6, 9, 12, 15, 1, GOLD_LIGHT)
                g.thickLine(18, 9, 12, 15, 1, GOLD_MID)
            }
            "chevron_right" -> {
                g.thickLine(9, 6, 15, 12, 1, GOLD_LIGHT)
                g.thickLine(9, 18, 15, 12, 1, GOLD_MID)
            }
            "next_arrow" -> {
                g.triangle(6, 6, 13, 12, 6, 18, GOLD_LIGHT)
                g.triangle(13, 6, 20, 12, 13, 18, WHITE)
            }
            "coin" -> {
                g.shadedEllipse(12, 12, 7, 7, LIGHTNING_LIGHT, GOLD_MID, GOLD_DARK)
                g.rect(11, 8, 2, 8, LIGHTNING_DARK)
            }
            else -> {
                g.shadedEllipse(12, 12, 5, 5, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
            }
        }
        g.addOutline()
        return g.toImageBitmap()
    }

    fun drawSkillIcon(skillId: String, element: ElementType, tier: SkillTier): ImageBitmap {
        val g = PixelGrid(24, 24)
        val (eLight, eMid, eDark) = when (element) {
            ElementType.FIRE -> Triple(FIRE_LIGHT, FIRE_MID, FIRE_DARK)
            ElementType.WATER -> Triple(WATER_HIGHLIGHT, BLUE_LIGHT, BLUE_DARK)
            ElementType.WIND -> Triple(GREEN_LIGHT, GREEN_MID, GREEN_DARK)
            ElementType.EARTH -> Triple(EARTH_LIGHT, EARTH_MID, EARTH_DARK)
            ElementType.LIGHTNING -> Triple(LIGHTNING_LIGHT, LIGHTNING_MID, LIGHTNING_DARK)
            ElementType.DARK -> Triple(MAGENTA_STRAP, DARK_LIGHT, DARK_SHADOW)
            ElementType.HOLY -> Triple(WHITE, GOLD_LIGHT, GOLD_MID)
            ElementType.PHYSICAL -> Triple(WHITE, STEEL_LIGHT, STEEL_DARK)
        }

        // Subtle tier-colored inner corner aura dots
        if (tier.ordinal >= SkillTier.MASTER.ordinal) {
            g.px(4, 4, eLight); g.px(19, 4, eLight); g.px(4, 19, eLight); g.px(19, 19, eLight)
        }

        when (skillId) {
            "sw_slash" -> {
                g.thickLine(5, 17, 17, 5, 2, STEEL_LIGHT)
                g.thickLine(7, 19, 19, 7, 1, WHITE)
                g.rect(4, 15, 4, 4, GOLD_MID)
            }
            "sw_whirl" -> {
                for (a in 0 until 270 step 25) {
                    val r = Math.toRadians(a.toDouble())
                    g.rect((12 + kotlin.math.cos(r) * 7).toInt(), (12 + kotlin.math.sin(r) * 7).toInt(), 2, 2, eLight)
                }
                g.thickLine(6, 12, 18, 12, 1, WHITE)
            }
            "sw_flame_arc" -> {
                g.thickLine(5, 18, 18, 5, 2, eMid)
                g.line(6, 17, 18, 5, WHITE)
                g.ellipse(15, 9, 4, 4, eLight)
            }
            "sw_earth_shatter" -> {
                g.shadedRect(6, 11, 12, 8, eLight, eMid, eDark)
                g.thickLine(12, 4, 12, 13, 1, STEEL_LIGHT)
                g.line(7, 18, 17, 18, OUTLINE)
            }
            "sw_thunder_rush" -> {
                g.thickLine(5, 17, 19, 5, 2, eLight)
                g.line(8, 7, 14, 12, WHITE)
                g.line(14, 12, 11, 18, eMid)
            }
            "sw_sword_god" -> {
                g.thickLine(6, 18, 18, 6, 2, GOLD_LIGHT)
                g.thickLine(6, 6, 18, 18, 2, WHITE)
                g.ellipse(12, 12, 3, 3, GOLD_MID)
            }
            "mg_fireball" -> {
                g.shadedEllipse(13, 12, 6, 6, eLight, eMid, eDark)
                g.ellipse(14, 11, 2, 2, WHITE)
                g.line(4, 16, 8, 13, eLight)
                g.line(5, 12, 9, 10, eMid)
            }
            "mg_aqua_burst" -> {
                g.shadedEllipse(12, 14, 7, 5, eLight, BLUE_MID, eDark)
                g.rect(8, 8, 3, 4, eLight)
                g.rect(14, 6, 3, 4, WHITE)
            }
            "mg_gale_blade" -> {
                g.thickLine(5, 16, 18, 7, 1, eLight)
                g.thickLine(6, 19, 19, 11, 1, WHITE)
                g.thickLine(5, 11, 15, 5, 1, eMid)
            }
            "mg_lightning" -> {
                g.thickLine(14, 3, 8, 12, 2, eMid)
                g.thickLine(8, 12, 15, 13, 2, eLight)
                g.thickLine(15, 13, 10, 21, 2, WHITE)
            }
            "mg_void_nova" -> {
                g.shadedEllipse(12, 12, 7, 7, eMid, eDark, OUTLINE)
                g.ellipse(12, 12, 3, 3, eLight)
                g.px(12, 12, WHITE)
            }
            "mg_starfall" -> {
                g.thickLine(16, 4, 8, 15, 2, GOLD_LIGHT)
                g.shadedEllipse(8, 15, 4, 4, WHITE, GOLD_LIGHT, FIRE_MID)
            }
            "sp_heal" -> {
                g.shadedRect(10, 5, 4, 14, eLight, eMid, eDark)
                g.shadedRect(5, 10, 14, 4, eLight, eMid, eDark)
                g.px(12, 12, WHITE)
            }
            "sp_valor" -> {
                g.shadedRect(7, 6, 10, 10, eLight, eMid, eDark)
                g.triangle(7, 16, 12, 20, 17, 16, eDark)
                g.rect(11, 8, 2, 8, WHITE)
            }
            "sp_stone_skin" -> {
                g.shadedRect(6, 6, 12, 12, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                g.rect(8, 8, 8, 8, STEEL_LIGHT)
            }
            "sp_sanctuary" -> {
                g.ellipse(12, 16, 7, 3, GOLD_MID)
                g.rect(10, 6, 4, 10, WHITE)
                g.rect(7, 9, 10, 2, GOLD_LIGHT)
            }
            "sp_mana_spring" -> {
                g.triangle(12, 4, 7, 14, 17, 14, BLUE_LIGHT)
                g.shadedEllipse(12, 15, 5, 4, WATER_HIGHLIGHT, BLUE_MID, BLUE_DARK)
            }
            "sp_revival" -> {
                g.ellipse(12, 8, 6, 3, GOLD_LIGHT)
                g.triangle(5, 14, 11, 10, 10, 19, WHITE)
                g.triangle(19, 14, 13, 10, 14, 19, WHITE)
            }
            "as_shadow_step" -> {
                g.thickLine(5, 18, 18, 5, 2, DARK_LIGHT)
                g.line(6, 17, 18, 5, WHITE)
                g.ellipse(7, 16, 3, 3, DARK_SHADOW)
            }
            "ar_pierce_shot" -> {
                g.line(4, 12, 19, 12, GREEN_LIGHT)
                g.triangle(15, 8, 21, 12, 15, 16, WHITE)
                g.line(5, 9, 9, 12, GREEN_MID); g.line(5, 15, 9, 12, GREEN_MID)
            }
            "bd_pilfer_strike" -> {
                g.thickLine(5, 17, 16, 6, 1, STEEL_LIGHT)
                g.shadedEllipse(16, 15, 4, 4, LIGHTNING_LIGHT, GOLD_MID, GOLD_DARK)
            }
            "rg_aegis_bastion" -> {
                g.shadedRect(6, 5, 12, 10, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.triangle(6, 15, 12, 20, 18, 15, GOLD_DARK)
                g.rect(10, 8, 4, 7, WHITE)
            }
            else -> {
                g.shadedEllipse(12, 12, 6, 6, eLight, eMid, eDark)
                if (abs(12 - 12) == 0) g.px(12, 12, WHITE)
            }
        }
        g.addOutline()
        return g.toImageBitmap()
    }

    fun drawTimeIcon(phase: TimePhase): ImageBitmap {
        val g = PixelGrid(24, 24)
        when (phase) {
            TimePhase.PAGI -> {
                // Soft golden rising sun over morning meadow horizon
                g.shadedEllipse(12, 13, 5, 5, LIGHTNING_LIGHT, GOLD_LIGHT, GOLD_MID)
                g.line(12, 4, 12, 6, LIGHTNING_LIGHT)
                g.line(6, 7, 8, 9, GOLD_LIGHT)
                g.line(18, 7, 16, 9, GOLD_LIGHT)
                g.rect(3, 15, 18, 4, GREEN_MID)
                g.rect(4, 15, 16, 1, GREEN_LIGHT)
            }
            TimePhase.SIANG -> {
                // Radiant midday sun
                g.shadedEllipse(12, 12, 6, 6, WHITE, LIGHTNING_LIGHT, GOLD_MID)
                g.rect(11, 2, 2, 3, LIGHTNING_LIGHT)
                g.rect(11, 19, 2, 3, LIGHTNING_LIGHT)
                g.rect(2, 11, 3, 2, LIGHTNING_LIGHT)
                g.rect(19, 11, 3, 2, LIGHTNING_LIGHT)
                g.px(5, 5, GOLD_LIGHT); g.px(18, 5, GOLD_LIGHT)
                g.px(5, 18, GOLD_LIGHT); g.px(18, 18, GOLD_LIGHT)
            }
            TimePhase.SORE -> {
                // Warm orange sunset above dark horizon
                g.shadedEllipse(12, 12, 5, 5, FIRE_LIGHT, FIRE_MID, CRIMSON_MID)
                g.line(5, 14, 19, 14, GOLD_MID)
                g.rect(3, 16, 18, 3, BROWN_DARK)
            }
            TimePhase.MALAM -> {
                // Crescent moon + evening star
                g.shadedEllipse(11, 12, 6, 6, WATER_HIGHLIGHT, BLUE_LIGHT, BLUE_MID)
                g.ellipse(14, 10, 5, 5, 0)
                g.rect(17, 5, 2, 2, LIGHTNING_LIGHT)
                g.px(18, 16, WHITE)
            }
            TimePhase.TENGAH_MALAM -> {
                // Deep midnight slim crescent + twinkling stars
                g.shadedEllipse(10, 12, 6, 6, CREAM, GOLD_LIGHT, DARK_LIGHT)
                g.ellipse(13, 11, 5, 5, 0)
                g.px(17, 6, WHITE); g.px(19, 12, LIGHTNING_LIGHT); g.px(16, 18, BLUE_LIGHT)
            }
        }
        g.addOutline()
        return g.toImageBitmap()
    }
}
