package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.Direction
import com.example.model.HairColor
import com.example.model.HeroPath
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.pixel.PixelGrid.Companion.BLUE_DARK
import com.example.pixel.PixelGrid.Companion.BLUE_LIGHT
import com.example.pixel.PixelGrid.Companion.BLUE_MID
import com.example.pixel.PixelGrid.Companion.BROWN_DARK
import com.example.pixel.PixelGrid.Companion.BROWN_LIGHT
import com.example.pixel.PixelGrid.Companion.BROWN_MID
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
import com.example.pixel.PixelGrid.Companion.LIGHTNING_LIGHT
import com.example.pixel.PixelGrid.Companion.OUTLINE
import com.example.pixel.PixelGrid.Companion.STEEL_DARK
import com.example.pixel.PixelGrid.Companion.STEEL_LIGHT
import com.example.pixel.PixelGrid.Companion.STEEL_MID
import com.example.pixel.PixelGrid.Companion.WHITE

internal object PixelEntitySprites {

    fun drawPlayer(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        dir: Direction,
        anim: PlayerAnimState,
        frame: Int
    ): ImageBitmap {
        val g = PixelGrid(32, 48)
        val tunicLight: Int
        val tunicMid: Int
        val tunicDark: Int
        when (path) {
            HeroPath.SWORD -> { tunicLight = CRIMSON_LIGHT; tunicMid = CRIMSON_MID; tunicDark = CRIMSON_DARK }
            HeroPath.MAGIC -> { tunicLight = BLUE_LIGHT; tunicMid = BLUE_MID; tunicDark = BLUE_DARK }
            HeroPath.SUPPORT -> { tunicLight = EARTH_LIGHT; tunicMid = EARTH_MID; tunicDark = EARTH_DARK }
        }

        val bobY = when (anim) {
            PlayerAnimState.IDLE -> if (frame % 4 == 1 || frame % 4 == 2) 1 else 0
            PlayerAnimState.WALK -> if (frame % 2 == 1) -1 else 0
            PlayerAnimState.HURT -> -1
            PlayerAnimState.DEATH -> (frame.coerceAtMost(4) * 3)
            else -> 0
        }
        val stride = if (anim == PlayerAnimState.WALK) {
            when (frame % 4) { 1 -> 2; 3 -> -2; else -> 0 }
        } else 0

        if (anim == PlayerAnimState.DEATH && frame >= 4) {
            // Fallen pose on bottom-center anchor
            g.ellipse(16, 43, 11, 3, OUTLINE)
            g.rect(7, 38, 18, 6, tunicMid)
            g.rect(7, 38, 8, 6, skin.mid)
            g.rect(6, 37, 6, 5, hair.light)
            g.addOutline()
            return g.toImageBitmap()
        }

        // Boots (bottom-center anchor y = 45)
        val leftBootY = 41 + (if (stride > 0) -1 else 0)
        val rightBootY = 41 + (if (stride < 0) -1 else 0)
        if (dir == Direction.LEFT || dir == Direction.RIGHT) {
            g.rect(12 + stride, leftBootY, 5, 5, BROWN_MID)
            g.rect(15 - stride, rightBootY, 5, 5, BROWN_DARK)
        } else {
            g.rect(10, leftBootY, 5, 5, BROWN_MID)
            g.rect(17, rightBootY, 5, 5, BROWN_MID)
            g.rect(10, leftBootY + 3, 5, 2, BROWN_DARK)
            g.rect(17, rightBootY + 3, 5, 2, BROWN_DARK)
        }

        // Trousers
        g.rect(11, 35 + bobY, 10, 6, BROWN_DARK)

        // Torso / Tunic + Belt
        val torsoX = 9
        val torsoY = 23 + bobY
        g.rect(torsoX, torsoY, 14, 13, tunicMid)
        g.rect(torsoX, torsoY, 5, 11, tunicLight)
        g.rect(torsoX + 10, torsoY + 1, 4, 11, tunicDark)
        // Belt & gold buckle
        g.rect(torsoX, torsoY + 8, 14, 2, BROWN_DARK)
        g.rect(15, torsoY + 8, 3, 2, GOLD_MID)

        // Support backpack or Magic collar
        if (path == HeroPath.SUPPORT && dir != Direction.DOWN) {
            g.rect(11, torsoY + 1, 10, 9, EARTH_DARK)
            g.rect(12, torsoY + 2, 8, 3, EARTH_MID)
        } else if (path == HeroPath.MAGIC) {
            g.rect(10, torsoY, 12, 3, GOLD_MID)
        }

        // Arms (1px separation where readable)
        val armSwing = if (anim == PlayerAnimState.ATTACK) -4 else if (anim == PlayerAnimState.CAST) -5 else 0
        when (dir) {
            Direction.DOWN, Direction.UP -> {
                g.rect(6, torsoY + 1, 3, 9, tunicMid)
                g.rect(6, torsoY + 9, 3, 2, skin.mid)
                g.rect(23, torsoY + 1 + armSwing, 3, 9, tunicLight)
                g.rect(23, torsoY + 9 + armSwing, 3, 2, skin.light)
            }
            Direction.LEFT -> {
                g.rect(13, torsoY + 2 + armSwing, 4, 8, tunicLight)
                g.rect(13, torsoY + 9 + armSwing, 4, 2, skin.light)
            }
            Direction.RIGHT -> {
                g.rect(15, torsoY + 2 + armSwing, 4, 8, tunicLight)
                g.rect(15, torsoY + 9 + armSwing, 4, 2, skin.light)
            }
        }

        // Oversized readable head (14-18px tall, Art Bible 3.1)
        val headY = 7 + bobY
        g.ellipse(16, headY + 8, 7, 7, skin.mid)
        g.rect(10, headY + 3, 5, 9, skin.light)
        g.rect(18, headY + 4, 4, 8, skin.shadow)

        // Hair + Eyes
        when (dir) {
            Direction.DOWN -> {
                g.ellipse(16, headY + 4, 8, 5, hair.light)
                g.rect(9, headY + 4, 2, 6, hair.shadow)
                g.rect(21, headY + 4, 2, 6, hair.shadow)
                // Eyes
                g.rect(12, headY + 9, 2, 3, OUTLINE)
                g.rect(18, headY + 9, 2, 3, OUTLINE)
                g.px(12, headY + 9, WHITE)
                g.px(18, headY + 9, WHITE)
            }
            Direction.UP -> {
                g.ellipse(16, headY + 7, 8, 7, hair.light)
                g.rect(10, headY + 9, 12, 5, hair.shadow)
            }
            Direction.LEFT -> {
                g.ellipse(16, headY + 5, 8, 6, hair.light)
                g.rect(14, headY + 5, 9, 8, hair.shadow)
                g.rect(11, headY + 9, 2, 3, OUTLINE)
                g.px(11, headY + 9, WHITE)
            }
            Direction.RIGHT -> {
                g.ellipse(16, headY + 5, 8, 6, hair.light)
                g.rect(9, headY + 5, 9, 8, hair.shadow)
                g.rect(19, headY + 9, 2, 3, OUTLINE)
                g.px(20, headY + 9, WHITE)
            }
        }

        // Weapon in hand during attack/cast or idle side
        val showWeapon = anim == PlayerAnimState.ATTACK || anim == PlayerAnimState.CAST || dir != Direction.UP
        if (showWeapon) {
            val wx = when (dir) {
                Direction.LEFT -> 4
                Direction.RIGHT -> 25
                else -> 25
            }
            val wy = if (anim == PlayerAnimState.ATTACK || anim == PlayerAnimState.CAST) 14 + bobY else 22 + bobY
            when (path) {
                HeroPath.SWORD -> {
                    g.rect(wx, wy, 2, 11, STEEL_LIGHT)
                    g.px(wx + 1, wy + 2, STEEL_MID)
                    g.rect(wx - 1, wy + 10, 4, 2, GOLD_MID)
                }
                HeroPath.MAGIC -> {
                    g.rect(wx, wy - 2, 2, 16, EARTH_DARK)
                    g.rect(wx - 1, wy - 4, 4, 4, BLUE_MID)
                    g.px(wx, wy - 3, BLUE_LIGHT)
                }
                HeroPath.SUPPORT -> {
                    g.rect(wx, wy + 2, 2, 10, EARTH_LIGHT)
                    g.rect(wx - 1, wy, 4, 3, GREEN_MID)
                }
            }
        }

        if (anim == PlayerAnimState.HURT) {
            g.rect(12, 18, 8, 8, CRIMSON_LIGHT)
        }

        g.addOutline()
        return g.toImageBitmap()
    }

    fun drawNpc(npcId: String, frame: Int): ImageBitmap {
        val g = PixelGrid(32, 48)
        val bob = if (frame % 4 == 1 || frame % 4 == 2) 1 else 0

        // Common boots & legs
        g.rect(10, 41, 5, 5, BROWN_DARK)
        g.rect(17, 41, 5, 5, BROWN_DARK)
        g.rect(10, 34 + bob, 12, 8, BROWN_MID)

        when (npcId) {
            "blacksmith" -> {
                // Muscular build, leather apron, beard, hammer
                g.rect(8, 22 + bob, 16, 14, EARTH_MID)
                g.rect(10, 23 + bob, 12, 13, BROWN_MID) // leather apron
                g.ellipse(16, 15 + bob, 7, 7, SkinTone.SKIN_2.mid)
                g.rect(10, 17 + bob, 12, 6, STEEL_MID) // beard
                g.rect(12, 13 + bob, 2, 2, OUTLINE); g.rect(18, 13 + bob, 2, 2, OUTLINE)
                // Blacksmith hammer
                g.rect(25, 19 + bob, 2, 13, EARTH_DARK)
                g.rect(23, 17 + bob, 6, 4, STEEL_LIGHT)
            }
            "alchemist" -> {
                // Green robe, glasses, glowing potion bottle
                g.rect(9, 22 + bob, 14, 17, GREEN_DARK)
                g.rect(11, 22 + bob, 10, 15, GREEN_MID)
                g.ellipse(16, 14 + bob, 6, 7, SkinTone.SKIN_1.mid)
                g.ellipse(16, 10 + bob, 7, 4, HairColor.BLONDE.light)
                // Glasses
                g.rect(11, 13 + bob, 4, 3, BLUE_LIGHT)
                g.rect(17, 13 + bob, 4, 3, BLUE_LIGHT)
                // Small vial
                g.rect(5, 27 + bob, 3, 5, BLUE_MID)
                g.px(6, 26 + bob, WHITE)
            }
            "cook" -> {
                // Round belly, white apron, tall chef hat
                g.rect(7, 22 + bob, 18, 14, WHITE)
                g.rect(9, 24 + bob, 14, 10, CREAM)
                g.ellipse(16, 15 + bob, 7, 6, SkinTone.SKIN_1.mid)
                g.rect(10, 4 + bob, 12, 8, WHITE) // Chef hat
                g.rect(9, 9 + bob, 14, 3, CREAM)
                g.rect(12, 14 + bob, 2, 2, OUTLINE); g.rect(18, 14 + bob, 2, 2, OUTLINE)
                g.rect(24, 24 + bob, 4, 4, CRIMSON_LIGHT) // Tomato/spoon
            }
            "merchant" -> {
                // Purple robe, gold coins
                g.rect(9, 22 + bob, 14, 16, DARK_MID)
                g.rect(11, 23 + bob, 10, 14, DARK_LIGHT)
                g.rect(13, 22 + bob, 6, 16, GOLD_MID)
                g.ellipse(16, 14 + bob, 6, 7, SkinTone.SKIN_2.mid)
                g.ellipse(16, 10 + bob, 7, 4, HairColor.BLACK.light)
                g.rect(12, 13 + bob, 2, 2, OUTLINE); g.rect(18, 13 + bob, 2, 2, OUTLINE)
                g.rect(4, 27 + bob, 4, 4, GOLD_LIGHT) // Gold pouch
            }
            "guild_master" -> {
                // Broad steel armor, dark blue cape, quest board/scroll
                g.rect(7, 21 + bob, 18, 15, BLUE_DARK)
                g.rect(9, 22 + bob, 14, 12, STEEL_MID)
                g.rect(11, 23 + bob, 10, 6, STEEL_LIGHT)
                g.ellipse(16, 14 + bob, 7, 7, SkinTone.SKIN_1.mid)
                g.ellipse(16, 10 + bob, 7, 4, HairColor.BROWN.light)
                g.rect(12, 13 + bob, 2, 2, OUTLINE); g.rect(18, 13 + bob, 2, 2, OUTLINE)
                g.rect(24, 23 + bob, 5, 9, EARTH_LIGHT) // Quest clipboard
            }
            "king_noble" -> {
                // Gold robe, crimson cape, golden crown
                g.rect(8, 22 + bob, 16, 17, CRIMSON_MID)
                g.rect(10, 22 + bob, 12, 16, GOLD_MID)
                g.rect(13, 23 + bob, 6, 14, GOLD_LIGHT)
                g.ellipse(16, 15 + bob, 6, 6, SkinTone.SKIN_1.mid)
                // Crown
                g.rect(10, 6 + bob, 12, 5, GOLD_MID)
                g.px(11, 5 + bob, GOLD_LIGHT); g.px(16, 4 + bob, GOLD_LIGHT); g.px(20, 5 + bob, GOLD_LIGHT)
                g.rect(12, 14 + bob, 2, 2, OUTLINE); g.rect(18, 14 + bob, 2, 2, OUTLINE)
            }
            "village_girl" -> {
                // Pastel dress, bright ribbon
                g.rect(9, 23 + bob, 14, 15, BLUE_LIGHT)
                g.rect(11, 23 + bob, 10, 12, CREAM)
                g.ellipse(16, 15 + bob, 6, 7, SkinTone.SKIN_1.light)
                g.ellipse(16, 11 + bob, 7, 5, HairColor.RED.light)
                g.rect(12, 14 + bob, 2, 2, OUTLINE); g.rect(18, 14 + bob, 2, 2, OUTLINE)
            }
            else -> {
                // Citizen variants
                val shirt = if (npcId.endsWith("2")) GREEN_MID else EARTH_LIGHT
                g.rect(9, 22 + bob, 14, 14, shirt)
                g.ellipse(16, 14 + bob, 6, 7, SkinTone.SKIN_2.light)
                g.ellipse(16, 10 + bob, 7, 4, HairColor.BROWN.light)
                g.rect(12, 13 + bob, 2, 2, OUTLINE); g.rect(18, 13 + bob, 2, 2, OUTLINE)
            }
        }
        g.addOutline()
        return g.toImageBitmap()
    }

    fun drawMonster(monsterId: String, frame: Int, bossPhase: Int = 1): ImageBitmap {
        return when (monsterId) {
            "slime" -> drawSlime(frame)
            "giant_bat" -> drawGiantBat(frame)
            "assault_dog" -> drawAssaultDog(frame)
            "goblin" -> drawGoblin(frame)
            "wild_boar" -> drawWildBoar(48, 32, false, frame)
            "terminate_boar" -> drawWildBoar(64, 48, true, frame)
            "orc_warrior" -> drawOrcWarrior(frame)
            "poison_spider" -> drawPoisonSpider(frame)
            "red_leaf_tiger" -> drawRedLeafTiger(frame)
            "dark_mage" -> drawDarkMage(frame)
            "karentosaurus" -> drawKarentosaurus(frame)
            "iron_golem" -> drawIronGolem(frame)
            "red_dragon" -> drawDragon(128, 96, FIRE_LIGHT, FIRE_MID, FIRE_DARK, frame)
            "ancient_wyrm" -> drawDragon(192, 128, GOLD_LIGHT, GOLD_MID, EARTH_DARK, frame)
            "gal_farion" -> drawGalFarion(frame, bossPhase)
            "laplace_fragment" -> drawLaplaceFragment(frame, bossPhase)
            else -> drawSlime(frame)
        }
    }

    private fun drawSlime(frame: Int): ImageBitmap {
        val g = PixelGrid(32, 32)
        val squash = if (frame % 4 == 1) 2 else if (frame % 4 == 3) -2 else 0
        g.ellipse(16, 20 + squash / 2, 10 + squash, 8 - squash / 2, GREEN_MID)
        g.ellipse(14, 18 + squash / 2, 7, 5, GREEN_LIGHT)
        g.rect(9, 24, 14, 3, GREEN_DARK)
        // Gloss pixel cluster + eyes
        g.rect(11, 14 + squash / 2, 3, 2, WHITE)
        g.rect(12, 19 + squash / 2, 2, 3, OUTLINE)
        g.rect(18, 19 + squash / 2, 2, 3, OUTLINE)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawGiantBat(frame: Int): ImageBitmap {
        val g = PixelGrid(32, 32)
        val wingY = if (frame % 2 == 0) 11 else 18
        g.ellipse(16, 16, 5, 6, DARK_MID)
        g.ellipse(16, 15, 3, 4, DARK_LIGHT)
        // Wings
        g.line(11, 15, 3, wingY, DARK_SHADOW)
        g.line(11, 16, 5, wingY + 4, DARK_MID)
        g.line(21, 15, 29, wingY, DARK_SHADOW)
        g.line(21, 16, 27, wingY + 4, DARK_MID)
        g.rect(4, wingY, 7, 4, DARK_MID)
        g.rect(21, wingY, 7, 4, DARK_MID)
        // Bright glowing eyes & fangs
        g.px(14, 14, FIRE_LIGHT); g.px(18, 14, FIRE_LIGHT)
        g.px(14, 18, WHITE); g.px(18, 18, WHITE)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawAssaultDog(frame: Int): ImageBitmap {
        val g = PixelGrid(32, 32)
        val leg = if (frame % 2 == 0) 1 else -1
        g.rect(7, 15, 16, 8, EARTH_MID)
        g.rect(9, 15, 10, 4, EARTH_LIGHT)
        g.rect(19, 10, 8, 8, EARTH_MID) // head
        g.rect(20, 7, 2, 4, EARTH_DARK); g.rect(24, 7, 2, 4, EARTH_DARK) // ears
        g.rect(8 + leg, 22, 3, 6, EARTH_DARK)
        g.rect(19 - leg, 22, 3, 6, EARTH_DARK)
        g.px(24, 13, FIRE_LIGHT) // eye
        g.px(26, 16, WHITE) // fang
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawGoblin(frame: Int): ImageBitmap {
        val g = PixelGrid(32, 48)
        val bob = if (frame % 2 == 0) 0 else 1
        g.rect(11, 38, 4, 6, BROWN_DARK); g.rect(17, 38, 4, 6, BROWN_DARK)
        g.rect(10, 26 + bob, 12, 12, EARTH_MID)
        g.rect(11, 27 + bob, 10, 8, EARTH_DARK)
        g.ellipse(16, 18 + bob, 6, 6, GREEN_MID)
        g.ellipse(16, 17 + bob, 4, 4, GREEN_LIGHT)
        // Pointed ears
        g.rect(5, 16 + bob, 5, 3, GREEN_MID)
        g.rect(22, 16 + bob, 5, 3, GREEN_MID)
        // Eyes
        g.rect(13, 18 + bob, 2, 2, FIRE_LIGHT); g.rect(18, 18 + bob, 2, 2, FIRE_LIGHT)
        // Crude dagger
        g.rect(23, 24 + bob, 2, 9, STEEL_MID)
        g.rect(22, 28 + bob, 4, 2, BROWN_LIGHT)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawWildBoar(w: Int, h: Int, giant: Boolean, frame: Int): ImageBitmap {
        val g = PixelGrid(w, h)
        val cx = w / 2; val cy = h / 2 + 2
        val rx = if (giant) 22 else 15
        val ry = if (giant) 13 else 8
        val step = if (frame % 2 == 0) 1 else -1
        g.ellipse(cx, cy, rx, ry, EARTH_DARK)
        g.ellipse(cx - 2, cy - 2, rx - 4, ry - 3, EARTH_MID)
        if (giant) {
            // Natural bone armor plates
            g.rect(cx - 10, cy - ry + 2, 20, 6, BROWN_LIGHT)
        }
        // Tusks
        g.rect(cx + rx - 4, cy + 2, 6, 3, CREAM)
        g.px(cx + rx + 1, cy, WHITE)
        // Legs
        g.rect(cx - rx / 2 + step, cy + ry - 2, 4, 6, BROWN_DARK)
        g.rect(cx + rx / 3 - step, cy + ry - 2, 4, 6, BROWN_DARK)
        // Eye
        g.rect(cx + rx / 2, cy - 2, 2, 2, FIRE_LIGHT)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawOrcWarrior(frame: Int): ImageBitmap {
        val g = PixelGrid(48, 64)
        val bob = if (frame % 2 == 0) 0 else 2
        g.rect(14, 48, 7, 10, BROWN_DARK); g.rect(27, 48, 7, 10, BROWN_DARK)
        g.rect(11, 26 + bob, 26, 22, EARTH_MID)
        g.rect(13, 28 + bob, 22, 10, BROWN_MID)
        // Broad shoulders
        g.ellipse(11, 29 + bob, 6, 5, STEEL_MID)
        g.ellipse(37, 29 + bob, 6, 5, STEEL_MID)
        // Head
        g.ellipse(24, 17 + bob, 8, 8, GREEN_DARK)
        g.rect(20, 17 + bob, 2, 2, FIRE_LIGHT); g.rect(27, 17 + bob, 2, 2, FIRE_LIGHT)
        g.px(21, 21 + bob, WHITE); g.px(27, 21 + bob, WHITE)
        // Battle Axe
        g.rect(38, 12 + bob, 3, 28, BROWN_LIGHT)
        g.rect(34, 12 + bob, 10, 9, STEEL_LIGHT)
        g.rect(34, 18 + bob, 10, 3, STEEL_DARK)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawPoisonSpider(frame: Int): ImageBitmap {
        val g = PixelGrid(48, 48)
        val legOff = if (frame % 2 == 0) 2 else -2
        // 8 separated legs
        for (i in 0..3) {
            val yBase = 18 + i * 4
            g.line(16, yBase, 5, yBase - 4 + (if (i % 2 == 0) legOff else -legOff), DARK_SHADOW)
            g.line(32, yBase, 43, yBase - 4 + (if (i % 2 == 0) -legOff else legOff), DARK_SHADOW)
        }
        // Abdomen with venom pattern
        g.ellipse(24, 29, 10, 9, DARK_MID)
        g.ellipse(24, 28, 5, 4, GREEN_LIGHT)
        // Head
        g.ellipse(24, 16, 6, 5, DARK_LIGHT)
        g.px(22, 14, FIRE_LIGHT); g.px(26, 14, FIRE_LIGHT); g.px(24, 13, FIRE_LIGHT)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawRedLeafTiger(frame: Int): ImageBitmap {
        val g = PixelGrid(64, 48)
        val stride = if (frame % 2 == 0) 2 else -2
        g.ellipse(30, 26, 18, 9, FIRE_MID)
        g.ellipse(28, 24, 12, 5, FIRE_LIGHT)
        // Stripes + green leaf emblem on back
        for (sx in 18..38 step 6) {
            g.rect(sx, 20, 2, 10, FIRE_DARK)
        }
        g.ellipse(28, 19, 5, 3, GREEN_MID)
        g.px(28, 19, GREEN_LIGHT)
        // Head
        g.ellipse(47, 20, 8, 7, FIRE_MID)
        g.rect(49, 18, 2, 2, LIGHTNING_LIGHT)
        // Tail & legs
        g.line(12, 24, 4, 17 + stride, FIRE_DARK)
        g.rect(16 + stride, 33, 4, 9, FIRE_DARK)
        g.rect(39 - stride, 33, 4, 9, FIRE_DARK)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawDarkMage(frame: Int): ImageBitmap {
        val g = PixelGrid(48, 64)
        val floatY = if (frame % 2 == 0) 0 else -2
        // Dark hooded cloak
        g.ellipse(24, 38 + floatY, 13, 18, DARK_SHADOW)
        g.ellipse(24, 36 + floatY, 9, 14, DARK_MID)
        g.ellipse(24, 17 + floatY, 8, 9, DARK_MID)
        g.ellipse(24, 18 + floatY, 5, 5, OUTLINE)
        // Glowing violet eyes
        g.rect(21, 17 + floatY, 2, 2, DARK_LIGHT)
        g.rect(26, 17 + floatY, 2, 2, DARK_LIGHT)
        // Staff & rune
        g.rect(36, 14 + floatY, 3, 38, BROWN_DARK)
        g.ellipse(37, 12 + floatY, 5, 5, DARK_LIGHT)
        g.px(37, 12 + floatY, WHITE)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawKarentosaurus(frame: Int): ImageBitmap {
        val g = PixelGrid(96, 64)
        val step = if (frame % 2 == 0) 2 else -2
        // Heavy tail
        g.ellipse(22, 38, 16, 7, FIRE_DARK)
        // Torso
        g.ellipse(48, 34, 20, 14, FIRE_MID)
        g.ellipse(46, 30, 14, 8, FIRE_LIGHT)
        // Strong jaw & head
        g.ellipse(72, 20, 14, 10, FIRE_MID)
        g.rect(68, 25, 16, 5, CREAM) // teeth/jaw
        g.rect(74, 16, 3, 3, LIGHTNING_LIGHT)
        // Legs
        g.rect(38 + step, 45, 8, 14, FIRE_DARK)
        g.rect(54 - step, 45, 8, 14, FIRE_DARK)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawIronGolem(frame: Int): ImageBitmap {
        val g = PixelGrid(64, 96)
        val stomp = if (frame % 2 == 0) 0 else 2
        // Blocky legs
        g.rect(16, 64 + stomp, 12, 24, STEEL_DARK)
        g.rect(36, 64 - stomp, 12, 24, STEEL_DARK)
        // Massive torso + glowing elemental core
        g.rect(12, 26, 40, 38, STEEL_MID)
        g.rect(14, 28, 36, 10, STEEL_LIGHT)
        g.ellipse(32, 44, 7, 7, FIRE_MID)
        g.ellipse(32, 44, 4, 4, LIGHTNING_LIGHT)
        // Block head & broad arms
        g.rect(22, 10, 20, 16, STEEL_MID)
        g.rect(26, 16, 12, 3, FIRE_LIGHT)
        g.rect(3, 28, 9, 32, STEEL_DARK)
        g.rect(52, 28, 9, 32, STEEL_DARK)
        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawDragon(w: Int, h: Int, light: Int, mid: Int, dark: Int, frame: Int): ImageBitmap {
        val g = PixelGrid(w, h)
        val cx = w / 2; val cy = h / 2 + 4
        val wingLift = if (frame % 2 == 0) -10 else 6
        // Wide wings
        g.ellipse(cx - w / 4, cy - 12 + wingLift, w / 5, h / 5, dark)
        g.ellipse(cx + w / 4, cy - 12 + wingLift, w / 5, h / 5, dark)
        g.ellipse(cx - w / 4, cy - 14 + wingLift, w / 7, h / 7, mid)
        g.ellipse(cx + w / 4, cy - 14 + wingLift, w / 7, h / 7, mid)
        // Body & tail
        g.ellipse(cx, cy + 8, w / 7, h / 5, mid)
        g.ellipse(cx, cy + 6, w / 10, h / 7, light)
        g.ellipse(cx - w / 5, cy + h / 4, w / 8, h / 12, dark)
        // Horned head
        g.ellipse(cx, cy - h / 5, w / 10, h / 8, mid)
        g.rect(cx - 8, cy - h / 3, 4, 10, CREAM)
        g.rect(cx + 4, cy - h / 3, 4, 10, CREAM)
        g.rect(cx - 5, cy - h / 5, 3, 3, LIGHTNING_LIGHT)
        g.rect(cx + 2, cy - h / 5, 3, 3, LIGHTNING_LIGHT)
        g.addOutline()
        return g.toImageBitmap()
    }

    /**
     * Boss 01 — Gal Farion (192x192, Art Bible 6.1):
     * Golden-armored Sword Champion with large greatsword & deep red cape.
     * Phase 1: Normal; Phase 2: Blue aura; Phase 3: Red aura + glowing eyes.
     */
    private fun drawGalFarion(frame: Int, phase: Int): ImageBitmap {
        val g = PixelGrid(192, 192)
        val bob = if (frame % 2 == 0) 0 else 2

        // Phase Aura layer behind armor
        if (phase >= 2) {
            val auraCol = if (phase == 2) BLUE_LIGHT else FIRE_MID
            val auraRim = if (phase == 2) BLUE_MID else CRIMSON_LIGHT
            g.ellipse(96, 108 + bob, 60, 72, auraRim)
            g.ellipse(96, 108 + bob, 50, 62, auraCol)
        }

        // Deep Red Cape
        g.ellipse(96, 118 + bob, 44, 52, CRIMSON_DARK)
        g.ellipse(96, 114 + bob, 36, 44, CRIMSON_MID)

        // Golden Greaves & Boots (bottom-center anchor around y=180)
        g.rect(68, 134 + bob, 20, 44, GOLD_DARK)
        g.rect(104, 134 + bob, 20, 44, GOLD_DARK)
        g.rect(70, 136 + bob, 14, 34, GOLD_MID)
        g.rect(106, 136 + bob, 14, 34, GOLD_MID)

        // Golden Plate Torso & Broad Pauldrons
        g.rect(64, 72 + bob, 64, 64, GOLD_MID)
        g.rect(68, 76 + bob, 56, 30, GOLD_LIGHT)
        g.ellipse(54, 82 + bob, 18, 14, GOLD_MID)
        g.ellipse(138, 82 + bob, 18, 14, GOLD_MID)
        g.ellipse(54, 78 + bob, 12, 8, GOLD_LIGHT)
        g.ellipse(138, 78 + bob, 12, 8, GOLD_LIGHT)

        // Helmet & Crest
        g.ellipse(96, 48 + bob, 20, 22, GOLD_MID)
        g.ellipse(96, 44 + bob, 14, 14, GOLD_LIGHT)
        g.rect(82, 46 + bob, 28, 7, OUTLINE) // Visor slit
        val eyeCol = if (phase >= 3) FIRE_LIGHT else BLUE_LIGHT
        g.rect(86, 48 + bob, 6, 3, eyeCol)
        g.rect(100, 48 + bob, 6, 3, eyeCol)

        // Large Silver-Gold Greatsword
        g.rect(144, 34 + bob, 14, 110, STEEL_LIGHT)
        g.rect(151, 34 + bob, 7, 110, STEEL_MID)
        g.rect(128, 138 + bob, 44, 10, GOLD_MID)
        g.rect(146, 148 + bob, 10, 22, BROWN_MID)

        g.addOutline()
        return g.toImageBitmap()
    }

    /**
     * Boss 02 — Laplace Fragment (256x256, Art Bible 6.2):
     * Dark four-armed magical entity with purple chest crystal.
     * Phase 1: 4 distinct arms; Phase 2: Dark wings; Phase 3: Ascended intense violet glow.
     */
    private fun drawLaplaceFragment(frame: Int, phase: Int): ImageBitmap {
        val g = PixelGrid(256, 256)
        val hover = if (frame % 2 == 0) 0 else -4

        // Phase 2 & 3 Wings (distinct from arms)
        if (phase >= 2) {
            val wingCol = if (phase >= 3) DARK_LIGHT else DARK_MID
            g.ellipse(62, 100 + hover, 48, 34, DARK_SHADOW)
            g.ellipse(194, 100 + hover, 48, 34, DARK_SHADOW)
            g.ellipse(66, 98 + hover, 36, 22, wingCol)
            g.ellipse(190, 98 + hover, 36, 22, wingCol)
        }

        // Phase 3 Ascended glow aura
        if (phase >= 3) {
            g.ellipse(128, 128 + hover, 70, 92, DARK_LIGHT)
        }

        // Floating Dark Lower Robes / Anchor
        g.ellipse(128, 178 + hover, 34, 52, DARK_SHADOW)
        g.ellipse(128, 168 + hover, 24, 42, DARK_MID)

        // Upper Torso
        g.rect(96, 86 + hover, 64, 72, DARK_MID)
        g.rect(104, 90 + hover, 48, 44, DARK_SHADOW)

        // 4 Distinct Arms (easy to count, non-overlapping)
        // Upper pair
        g.line(96, 98 + hover, 46, 70 + hover, DARK_LIGHT)
        g.ellipse(46, 70 + hover, 8, 8, DARK_LIGHT)
        g.line(160, 98 + hover, 210, 70 + hover, DARK_LIGHT)
        g.ellipse(210, 70 + hover, 8, 8, DARK_LIGHT)
        // Lower pair
        g.line(96, 130 + hover, 42, 152 + hover, DARK_MID)
        g.ellipse(42, 152 + hover, 8, 8, DARK_LIGHT)
        g.line(160, 130 + hover, 214, 152 + hover, DARK_MID)
        g.ellipse(214, 152 + hover, 8, 8, DARK_LIGHT)

        // Minimalist Head
        g.ellipse(128, 56 + hover, 22, 26, DARK_MID)
        g.ellipse(128, 54 + hover, 16, 18, DARK_LIGHT)
        g.rect(116, 56 + hover, 6, 4, WHITE)
        g.rect(134, 56 + hover, 6, 4, WHITE)

        // Focal Point: Purple Chest Crystal
        g.ellipse(128, 118 + hover, 14, 20, DARK_LIGHT)
        g.ellipse(128, 118 + hover, 8, 12, WHITE)

        g.addOutline()
        return g.toImageBitmap()
    }
}
