package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.CharacterAppearance
import com.example.model.CharacterGender
import com.example.model.Direction
import com.example.model.EnemyAnimState
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.HeroAccessory
import com.example.model.HeroPath
import com.example.model.NpcRace
import com.example.model.OutfitStyle
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.pixel.PixelGrid.Companion.BLUE_DARK
import com.example.pixel.PixelGrid.Companion.BLUE_LIGHT
import com.example.pixel.PixelGrid.Companion.BLUE_MID
import com.example.pixel.PixelGrid.Companion.BROWN_DARK
import com.example.pixel.PixelGrid.Companion.BROWN_LIGHT
import com.example.pixel.PixelGrid.Companion.BROWN_MID
import com.example.pixel.PixelGrid.Companion.CHARCOAL_ARMOR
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
import com.example.pixel.PixelGrid.Companion.MINT_DARK
import com.example.pixel.PixelGrid.Companion.MINT_HIGHLIGHT
import com.example.pixel.PixelGrid.Companion.MINT_LIGHT
import com.example.pixel.PixelGrid.Companion.MINT_MID
import com.example.pixel.PixelGrid.Companion.OUTLINE
import com.example.pixel.PixelGrid.Companion.STEEL_DARK
import com.example.pixel.PixelGrid.Companion.STEEL_LIGHT
import com.example.pixel.PixelGrid.Companion.STEEL_MID
import com.example.pixel.PixelGrid.Companion.WATER_HIGHLIGHT
import com.example.pixel.PixelGrid.Companion.WHITE

internal object PixelEntitySprites {

    fun drawPlayer(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        dir: Direction,
        anim: PlayerAnimState,
        frame: Int,
        appearance: CharacterAppearance = CharacterAppearance()
    ): ImageBitmap {
        val g = PixelGrid(32, 48)
        val tunicLight: Int
        val tunicMid: Int
        val tunicDark: Int
        if (appearance.outfitStyle != OutfitStyle.DEFAULT) {
            tunicLight = appearance.outfitStyle.lightHex
            tunicMid = appearance.outfitStyle.midHex
            tunicDark = appearance.outfitStyle.darkHex
        } else {
            when (path) {
                HeroPath.SWORD -> { tunicLight = CRIMSON_LIGHT; tunicMid = CRIMSON_MID; tunicDark = CRIMSON_DARK }
                HeroPath.MAGIC -> { tunicLight = BLUE_LIGHT; tunicMid = BLUE_MID; tunicDark = BLUE_DARK }
                HeroPath.SUPPORT -> { tunicLight = EARTH_LIGHT; tunicMid = EARTH_MID; tunicDark = EARTH_DARK }
                HeroPath.ASSASSIN -> { tunicLight = DARK_LIGHT; tunicMid = CHARCOAL_ARMOR; tunicDark = DARK_SHADOW }
                HeroPath.ARCHER -> { tunicLight = GREEN_LIGHT; tunicMid = GREEN_MID; tunicDark = GREEN_DARK }
                HeroPath.BANDIT -> { tunicLight = FIRE_MID; tunicMid = BROWN_MID; tunicDark = CRIMSON_DARK }
                HeroPath.ROYAL_GUARD -> { tunicLight = STEEL_LIGHT; tunicMid = GOLD_MID; tunicDark = STEEL_DARK }
            }
        }

        val capeMid = if (tunicMid == CRIMSON_MID) BLUE_DARK else CRIMSON_MID
        val capeDark = if (tunicMid == CRIMSON_MID) CHARCOAL_ARMOR else CRIMSON_DARK
        val isFemale = appearance.gender == CharacterGender.FEMALE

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
            g.ellipse(16, 43, 11, 3, OUTLINE)
            g.rect(7, 38, 18, 6, tunicMid)
            g.rect(7, 38, 8, 6, skin.mid)
            g.rect(6, 37, 6, 5, hair.light)
            g.addOutline()
            return g.toImageBitmap()
        }

        val torsoX = 9
        val torsoY = 23 + bobY

        // Hero Cape behind legs/torso (visible around edges when facing down/side)
        if (appearance.accessory == HeroAccessory.CAPE && dir != Direction.UP) {
            val flutter = if (stride != 0) 1 else 0
            when (dir) {
                Direction.DOWN -> {
                    g.rect(7, torsoY + 2, 18, 17, capeDark)
                    g.rect(8, torsoY + 3, 16, 15, capeMid)
                }
                Direction.LEFT -> {
                    g.triangle(16, torsoY + 1, 26 + flutter, torsoY + 17, 15, torsoY + 17, capeDark)
                    g.triangle(16, torsoY + 2, 24 + flutter, torsoY + 15, 16, torsoY + 15, capeMid)
                }
                Direction.RIGHT -> {
                    g.triangle(16, torsoY + 1, 6 - flutter, torsoY + 17, 17, torsoY + 17, capeDark)
                    g.triangle(16, torsoY + 2, 8 - flutter, torsoY + 15, 16, torsoY + 15, capeMid)
                }
                else -> {}
            }
        }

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

        g.rect(11, 35 + bobY, 10, 6, BROWN_DARK)
        if (isFemale) {
            // Subtle tapered tunic waist & flared hem for female hero silhouette
            g.rect(torsoX + 1, torsoY, 12, 10, tunicMid)
            g.rect(torsoX + 1, torsoY, 4, 9, tunicLight)
            g.rect(torsoX + 9, torsoY + 1, 4, 8, tunicDark)
            g.rect(torsoX, torsoY + 10, 14, 4, tunicMid)
            g.rect(torsoX, torsoY + 10, 5, 4, tunicLight)
            g.rect(torsoX + 1, torsoY + 8, 12, 2, BROWN_DARK)
            g.rect(15, torsoY + 8, 3, 2, GOLD_MID)
        } else {
            g.rect(torsoX, torsoY, 14, 13, tunicMid)
            g.rect(torsoX, torsoY, 5, 11, tunicLight)
            g.rect(torsoX + 10, torsoY + 1, 4, 11, tunicDark)
            g.rect(torsoX, torsoY + 8, 14, 2, BROWN_DARK)
            g.rect(15, torsoY + 8, 3, 2, GOLD_MID)
        }

        if (path == HeroPath.SUPPORT && dir != Direction.DOWN && appearance.outfitStyle == OutfitStyle.DEFAULT) {
            g.rect(11, torsoY + 1, 10, 9, EARTH_DARK)
            g.rect(12, torsoY + 2, 8, 3, EARTH_MID)
        } else if (path == HeroPath.MAGIC && appearance.outfitStyle == OutfitStyle.DEFAULT) {
            g.rect(10, torsoY, 12, 3, GOLD_MID)
        }

        // Cape full drape when facing UP
        if (appearance.accessory == HeroAccessory.CAPE && dir == Direction.UP) {
            g.rect(8, torsoY + 1, 16, 17, capeMid)
            g.rect(8, torsoY + 13, 16, 5, capeDark)
            g.rect(11, torsoY + 1, 10, 2, GOLD_MID)
        }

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

        // Shoulder Pauldrons accessory
        if (appearance.accessory == HeroAccessory.SHOULDER_GUARD) {
            when (dir) {
                Direction.DOWN, Direction.UP -> {
                    g.shadedRect(5, torsoY, 5, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                    g.shadedRect(22, torsoY + (armSwing / 2), 5, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                }
                Direction.LEFT -> g.shadedRect(12, torsoY + 1, 6, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                Direction.RIGHT -> g.shadedRect(14, torsoY + 1, 6, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
            }
        }

        // Traveler Scarf accessory
        if (appearance.accessory == HeroAccessory.SCARF) {
            g.rect(10, torsoY - 1, 12, 3, CRIMSON_MID)
            g.rect(11, torsoY, 10, 1, CRIMSON_LIGHT)
            if (dir != Direction.UP) {
                g.rect(18, torsoY + 2, 3, 6, CRIMSON_DARK)
                g.rect(18, torsoY + 2, 2, 5, CRIMSON_MID)
            } else {
                g.rect(13, torsoY + 2, 4, 5, CRIMSON_DARK)
            }
        }

        val headY = 7 + bobY

        // Long hair back-drape behind head/neck when facing down
        if (appearance.hairStyle == HairStyle.LONG && dir == Direction.DOWN) {
            g.rect(8, headY + 6, 3, 14, hair.shadow)
            g.rect(21, headY + 6, 3, 14, hair.shadow)
        }

        g.ellipse(16, headY + 8, 7, 7, skin.mid)
        g.rect(10, headY + 3, 5, 9, skin.light)
        g.rect(18, headY + 4, 4, 8, skin.shadow)

        // Eyes (front & side) + Female eyelash pixel nuance
        when (dir) {
            Direction.DOWN -> {
                g.rect(12, headY + 9, 2, 3, OUTLINE)
                g.rect(18, headY + 9, 2, 3, OUTLINE)
                g.px(12, headY + 9, WHITE)
                g.px(18, headY + 9, WHITE)
                if (isFemale) {
                    g.px(11, headY + 9, OUTLINE)
                    g.px(20, headY + 9, OUTLINE)
                    g.px(11, headY + 12, CRIMSON_LIGHT)
                    g.px(20, headY + 12, CRIMSON_LIGHT)
                }
            }
            Direction.LEFT -> {
                g.rect(11, headY + 9, 2, 3, OUTLINE)
                g.px(11, headY + 9, WHITE)
                if (isFemale) g.px(13, headY + 9, OUTLINE)
            }
            Direction.RIGHT -> {
                g.rect(19, headY + 9, 2, 3, OUTLINE)
                g.px(20, headY + 9, WHITE)
                if (isFemale) g.px(18, headY + 9, OUTLINE)
            }
            Direction.UP -> {}
        }

        // Glasses accessory (drawn over eyes)
        if (appearance.accessory == HeroAccessory.GLASSES && dir != Direction.UP) {
            when (dir) {
                Direction.DOWN -> {
                    g.rect(11, headY + 8, 4, 4, STEEL_LIGHT)
                    g.rect(17, headY + 8, 4, 4, STEEL_LIGHT)
                    g.rect(12, headY + 9, 2, 2, WATER_HIGHLIGHT)
                    g.rect(18, headY + 9, 2, 2, WATER_HIGHLIGHT)
                    g.rect(15, headY + 9, 2, 1, OUTLINE)
                }
                Direction.LEFT -> {
                    g.rect(10, headY + 8, 4, 4, STEEL_LIGHT)
                    g.rect(11, headY + 9, 2, 2, WATER_HIGHLIGHT)
                }
                Direction.RIGHT -> {
                    g.rect(18, headY + 8, 4, 4, STEEL_LIGHT)
                    g.rect(19, headY + 9, 2, 2, WATER_HIGHLIGHT)
                }
                else -> {}
            }
        }

        // Hair style variations across all 4 directions
        drawPlayerHair(g, appearance.hairStyle, hair, dir, headY)

        // Gold Circlet / Headband accessory
        if (appearance.accessory == HeroAccessory.HEADBAND) {
            when (dir) {
                Direction.DOWN -> {
                    g.rect(9, headY + 5, 14, 2, GOLD_MID)
                    g.px(16, headY + 5, WATER_HIGHLIGHT)
                }
                Direction.UP -> g.rect(9, headY + 5, 14, 2, GOLD_DARK)
                Direction.LEFT, Direction.RIGHT -> g.rect(10, headY + 5, 12, 2, GOLD_MID)
            }
        }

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
                HeroPath.ASSASSIN -> {
                    g.rect(wx, wy + 3, 2, 8, DARK_LIGHT)
                    g.px(wx, wy + 3, WHITE)
                    g.rect(wx - 1, wy + 10, 3, 2, CHARCOAL_ARMOR)
                }
                HeroPath.ARCHER -> {
                    g.rect(wx, wy, 2, 12, BROWN_MID)
                    g.px(wx + 1, wy + 1, BROWN_LIGHT)
                    g.line(wx - 1, wy + 1, wx - 1, wy + 10, CREAM)
                }
                HeroPath.BANDIT -> {
                    g.rect(wx, wy + 4, 3, 7, STEEL_LIGHT)
                    g.rect(wx - 1, wy + 10, 4, 2, CRIMSON_MID)
                }
                HeroPath.ROYAL_GUARD -> {
                    g.rect(wx, wy - 3, 2, 16, GOLD_LIGHT)
                    g.rect(wx - 2, wy + 4, 5, 7, STEEL_MID)
                    g.rect(wx - 1, wy + 5, 3, 5, GOLD_MID)
                }
            }
        }

        if (anim == PlayerAnimState.HURT) {
            g.rect(12, 18, 8, 8, CRIMSON_LIGHT)
        }

        g.addOutline()
        return g.toImageBitmap()
    }

    private fun drawPlayerHair(
        g: PixelGrid,
        style: HairStyle,
        hair: HairColor,
        dir: Direction,
        headY: Int
    ) {
        when (style) {
            HairStyle.SHORT -> {
                when (dir) {
                    Direction.DOWN -> {
                        g.ellipse(16, headY + 4, 8, 5, hair.light)
                        g.rect(9, headY + 4, 2, 6, hair.shadow)
                        g.rect(21, headY + 4, 2, 6, hair.shadow)
                    }
                    Direction.UP -> {
                        g.ellipse(16, headY + 7, 8, 7, hair.light)
                        g.rect(10, headY + 9, 12, 5, hair.shadow)
                    }
                    Direction.LEFT -> {
                        g.ellipse(16, headY + 5, 8, 6, hair.light)
                        g.rect(14, headY + 5, 9, 8, hair.shadow)
                    }
                    Direction.RIGHT -> {
                        g.ellipse(16, headY + 5, 8, 6, hair.light)
                        g.rect(9, headY + 5, 9, 8, hair.shadow)
                    }
                }
            }
            HairStyle.SPIKY -> {
                when (dir) {
                    Direction.DOWN -> {
                        g.ellipse(16, headY + 4, 8, 4, hair.light)
                        g.triangle(9, headY + 4, 11, headY - 3, 14, headY + 3, hair.light)
                        g.triangle(14, headY + 3, 16, headY - 4, 19, headY + 3, hair.light)
                        g.triangle(18, headY + 3, 21, headY - 3, 23, headY + 4, hair.shadow)
                        g.triangle(12, headY + 5, 14, headY + 8, 16, headY + 5, hair.shadow)
                        g.triangle(17, headY + 5, 19, headY + 8, 21, headY + 5, hair.shadow)
                    }
                    Direction.UP -> {
                        g.ellipse(16, headY + 7, 8, 6, hair.light)
                        g.triangle(9, headY + 4, 11, headY - 3, 14, headY + 3, hair.light)
                        g.triangle(14, headY + 3, 16, headY - 4, 19, headY + 3, hair.light)
                        g.triangle(18, headY + 3, 21, headY - 3, 23, headY + 4, hair.shadow)
                        g.rect(10, headY + 10, 12, 4, hair.shadow)
                    }
                    Direction.LEFT -> {
                        g.ellipse(16, headY + 5, 8, 5, hair.light)
                        g.rect(14, headY + 5, 9, 7, hair.shadow)
                        g.triangle(11, headY + 3, 13, headY - 3, 16, headY + 3, hair.light)
                        g.triangle(16, headY + 3, 21, headY - 2, 23, headY + 5, hair.shadow)
                    }
                    Direction.RIGHT -> {
                        g.ellipse(16, headY + 5, 8, 5, hair.light)
                        g.rect(9, headY + 5, 9, 7, hair.shadow)
                        g.triangle(9, headY + 5, 11, headY - 2, 16, headY + 3, hair.shadow)
                        g.triangle(16, headY + 3, 19, headY - 3, 21, headY + 3, hair.light)
                    }
                }
            }
            HairStyle.LONG -> {
                when (dir) {
                    Direction.DOWN -> {
                        g.ellipse(16, headY + 4, 8, 5, hair.light)
                        g.rect(8, headY + 4, 3, 14, hair.light)
                        g.rect(21, headY + 4, 3, 14, hair.shadow)
                    }
                    Direction.UP -> {
                        g.ellipse(16, headY + 7, 8, 7, hair.light)
                        g.rect(9, headY + 8, 14, 12, hair.light)
                        g.rect(10, headY + 12, 12, 8, hair.shadow)
                    }
                    Direction.LEFT -> {
                        g.ellipse(16, headY + 5, 8, 6, hair.light)
                        g.rect(14, headY + 5, 9, 15, hair.shadow)
                        g.rect(16, headY + 6, 5, 12, hair.light)
                    }
                    Direction.RIGHT -> {
                        g.ellipse(16, headY + 5, 8, 6, hair.light)
                        g.rect(9, headY + 5, 9, 15, hair.shadow)
                        g.rect(11, headY + 6, 5, 12, hair.light)
                    }
                }
            }
            HairStyle.PONYTAIL -> {
                when (dir) {
                    Direction.DOWN -> {
                        g.ellipse(16, headY + 4, 8, 5, hair.light)
                        g.rect(9, headY + 4, 2, 6, hair.shadow)
                        g.rect(21, headY + 4, 2, 6, hair.shadow)
                        g.rect(22, headY + 8, 3, 9, hair.shadow)
                        g.px(22, headY + 7, GOLD_MID)
                    }
                    Direction.UP -> {
                        g.ellipse(16, headY + 7, 8, 6, hair.light)
                        g.rect(14, headY + 9, 4, 2, GOLD_MID)
                        g.rect(13, headY + 11, 6, 9, hair.light)
                        g.rect(14, headY + 13, 4, 7, hair.shadow)
                    }
                    Direction.LEFT -> {
                        g.ellipse(16, headY + 5, 8, 5, hair.light)
                        g.rect(15, headY + 5, 7, 7, hair.shadow)
                        g.rect(22, headY + 5, 2, 3, GOLD_MID)
                        g.rect(23, headY + 6, 4, 10, hair.light)
                        g.rect(24, headY + 9, 3, 7, hair.shadow)
                    }
                    Direction.RIGHT -> {
                        g.ellipse(16, headY + 5, 8, 5, hair.light)
                        g.rect(10, headY + 5, 7, 7, hair.shadow)
                        g.rect(8, headY + 5, 2, 3, GOLD_MID)
                        g.rect(5, headY + 6, 4, 10, hair.light)
                        g.rect(5, headY + 9, 3, 7, hair.shadow)
                    }
                }
            }
            HairStyle.BRAIDED -> {
                when (dir) {
                    Direction.DOWN -> {
                        g.ellipse(16, headY + 4, 8, 5, hair.light)
                        // Twin segmented braids
                        g.rect(8, headY + 6, 3, 13, hair.light)
                        g.rect(21, headY + 6, 3, 13, hair.light)
                        g.px(9, headY + 9, hair.shadow); g.px(9, headY + 13, hair.shadow)
                        g.px(22, headY + 9, hair.shadow); g.px(22, headY + 13, hair.shadow)
                        g.rect(8, headY + 17, 3, 2, GOLD_MID)
                        g.rect(21, headY + 17, 3, 2, GOLD_MID)
                    }
                    Direction.UP -> {
                        g.ellipse(16, headY + 7, 8, 6, hair.light)
                        g.rect(11, headY + 10, 3, 10, hair.light)
                        g.rect(18, headY + 10, 3, 10, hair.light)
                        g.px(12, headY + 13, hair.shadow); g.px(19, headY + 13, hair.shadow)
                        g.rect(11, headY + 18, 3, 2, GOLD_MID)
                        g.rect(18, headY + 18, 3, 2, GOLD_MID)
                    }
                    Direction.LEFT -> {
                        g.ellipse(16, headY + 5, 8, 5, hair.light)
                        g.rect(15, headY + 5, 7, 8, hair.shadow)
                        g.rect(18, headY + 10, 3, 10, hair.light)
                        g.px(19, headY + 13, hair.shadow)
                        g.rect(18, headY + 18, 3, 2, GOLD_MID)
                    }
                    Direction.RIGHT -> {
                        g.ellipse(16, headY + 5, 8, 5, hair.light)
                        g.rect(10, headY + 5, 7, 8, hair.shadow)
                        g.rect(11, headY + 10, 3, 10, hair.light)
                        g.px(12, headY + 13, hair.shadow)
                        g.rect(11, headY + 18, 3, 2, GOLD_MID)
                    }
                }
            }
        }
    }

    /**
     * Fase 3 Upgraded 48x64 NPC Sprites:
     * Crisp 1px #1A0F05 outline, 3-tone shading, grounded shadow, and tailored visuals for every NPC.
     */
    fun drawNpc(npcId: String, frame: Int, race: NpcRace = NpcRace.HUMAN): ImageBitmap {
        val g = PixelGrid(48, 64)
        val bob = if (frame % 4 == 1 || frame % 4 == 2) 1 else 0

        // Beastman fluffy animal tail behind torso
        if (race == NpcRace.BEASTMAN) {
            g.shadedEllipse(36, 40 + bob, 6, 4, EARTH_LIGHT, EARTH_MID, BROWN_DARK)
            g.ellipse(39, 38 + bob, 3, 2, CREAM)
        }

        // Common shaded boots & trousers
        g.shadedRect(15, 51, 7, 7, BROWN_MID, BROWN_DARK, OUTLINE)
        g.shadedRect(26, 51, 7, 7, BROWN_MID, BROWN_DARK, OUTLINE)
        g.shadedRect(16, 44 + bob, 16, 9, BROWN_LIGHT, BROWN_MID, BROWN_DARK)

        when {
            npcId.startsWith("deren") -> {
                // Royal Horse Courier: riding cloak, satchel, feathered courier cap & horse crest beside him
                g.shadedRect(13, 27 + bob, 22, 20, BLUE_MID, BLUE_DARK, CHARCOAL_ARMOR)
                g.rect(18, 28 + bob, 12, 17, EARTH_MID)
                g.rect(16, 37 + bob, 16, 2, GOLD_MID)
                g.shadedEllipse(24, 17 + bob, 8, 9, SkinTone.SKIN_1.light, SkinTone.SKIN_1.mid, SkinTone.SKIN_1.shadow)
                g.shadedEllipse(24, 10 + bob, 10, 4, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
                g.line(31, 9 + bob, 35, 5 + bob, GOLD_LIGHT)
                g.rect(19, 16 + bob, 2, 3, OUTLINE); g.rect(27, 16 + bob, 2, 3, OUTLINE)
                g.px(19, 16 + bob, WHITE); g.px(27, 16 + bob, WHITE)
                // Mini horse head & bridle crest at right hand
                g.shadedRect(36, 30 + bob, 8, 12, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
                g.shadedRect(38, 25 + bob, 6, 7, BROWN_MID, BROWN_DARK, OUTLINE)
                g.rect(38, 28 + bob, 5, 2, GOLD_MID)
            }
            npcId == "blacksmith" -> {
                // Broad muscular chest + leather blacksmith apron + steel hammer
                g.shadedRect(13, 27 + bob, 22, 19, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                g.shadedRect(16, 29 + bob, 16, 17, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
                g.rect(16, 37 + bob, 16, 2, CHARCOAL_ARMOR)
                g.shadedRect(8, 28 + bob, 5, 13, SkinTone.SKIN_2.light, SkinTone.SKIN_2.mid, SkinTone.SKIN_2.shadow)
                g.shadedRect(35, 28 + bob, 5, 13, SkinTone.SKIN_2.light, SkinTone.SKIN_2.mid, SkinTone.SKIN_2.shadow)
                g.shadedEllipse(24, 18 + bob, 9, 9, SkinTone.SKIN_2.light, SkinTone.SKIN_2.mid, SkinTone.SKIN_2.shadow)
                g.shadedRect(16, 20 + bob, 16, 8, STEEL_LIGHT, STEEL_MID, STEEL_DARK) // thick beard
                g.rect(19, 15 + bob, 2, 3, OUTLINE); g.rect(27, 15 + bob, 2, 3, OUTLINE)
                g.px(19, 15 + bob, WHITE); g.px(27, 15 + bob, WHITE)
                g.thickLine(38, 40 + bob, 38, 22 + bob, 1, EARTH_DARK)
                g.shadedRect(34, 17 + bob, 9, 6, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
            }
            npcId == "alchemist" -> {
                // Emerald arcane scholar robe, round glasses, glowing elixir flask
                g.shadedRect(14, 27 + bob, 20, 22, GREEN_LIGHT, GREEN_MID, GREEN_DARK)
                g.shadedRect(19, 27 + bob, 10, 21, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.shadedEllipse(24, 17 + bob, 8, 9, SkinTone.SKIN_1.light, SkinTone.SKIN_1.mid, SkinTone.SKIN_1.shadow)
                g.shadedEllipse(24, 11 + bob, 9, 5, HairColor.BLONDE.light, HairColor.BLONDE.light, HairColor.BLONDE.shadow)
                g.rect(17, 16 + bob, 5, 4, BLUE_LIGHT); g.rect(26, 16 + bob, 5, 4, BLUE_LIGHT)
                g.px(19, 17 + bob, OUTLINE); g.px(28, 17 + bob, OUTLINE)
                g.shadedEllipse(8, 36 + bob, 4, 5, BLUE_LIGHT, BLUE_MID, BLUE_DARK)
                g.rect(7, 30 + bob, 3, 2, CREAM)
            }
            npcId == "cook" -> {
                // Cozy tavern chef apron, tall puffy toque, ladle
                g.shadedRect(12, 27 + bob, 24, 20, WHITE, CREAM, EARTH_LIGHT)
                g.rect(14, 38 + bob, 20, 2, CRIMSON_MID)
                g.shadedEllipse(24, 18 + bob, 9, 8, SkinTone.SKIN_1.light, SkinTone.SKIN_1.mid, SkinTone.SKIN_1.shadow)
                g.shadedRect(15, 4 + bob, 18, 10, WHITE, WHITE, CREAM)
                g.rect(14, 11 + bob, 20, 3, CREAM)
                g.rect(19, 16 + bob, 2, 3, OUTLINE); g.rect(27, 16 + bob, 2, 3, OUTLINE)
                g.thickLine(38, 39 + bob, 41, 25 + bob, 1, BROWN_MID)
                g.ellipse(41, 24 + bob, 3, 3, STEEL_LIGHT)
            }
            npcId == "guild_master" || npcId == "roa_quartermaster" -> {
                // Plate steel armor, deep cape, quest scroll / royal marshal crest
                val capeCol = if (npcId == "roa_quartermaster") CRIMSON_MID else BLUE_DARK
                g.shadedRect(12, 27 + bob, 24, 21, capeCol, capeCol, CHARCOAL_ARMOR)
                g.shadedRect(15, 28 + bob, 18, 15, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
                g.shadedEllipse(13, 28 + bob, 5, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.shadedEllipse(35, 28 + bob, 5, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.shadedEllipse(24, 17 + bob, 8, 9, SkinTone.SKIN_1.light, SkinTone.SKIN_1.mid, SkinTone.SKIN_1.shadow)
                g.shadedEllipse(24, 11 + bob, 9, 5, HairColor.BROWN.light, HairColor.BROWN.light, HairColor.BROWN.shadow)
                g.rect(19, 16 + bob, 2, 3, OUTLINE); g.rect(27, 16 + bob, 2, 3, OUTLINE)
                g.shadedRect(37, 29 + bob, 6, 11, CREAM, EARTH_LIGHT, EARTH_MID)
            }
            npcId == "king_noble" -> {
                // Crimson royal mantle, gold brocade tunic, tall jeweled crown
                g.shadedRect(12, 27 + bob, 24, 22, CRIMSON_LIGHT, CRIMSON_MID, CRIMSON_DARK)
                g.shadedRect(18, 28 + bob, 12, 20, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.shadedEllipse(24, 18 + bob, 8, 8, SkinTone.SKIN_1.light, SkinTone.SKIN_1.mid, SkinTone.SKIN_1.shadow)
                g.shadedRect(15, 6 + bob, 18, 6, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
                g.triangle(16, 6 + bob, 17, 2 + bob, 19, 6 + bob, GOLD_LIGHT)
                g.triangle(22, 6 + bob, 24, 1 + bob, 26, 6 + bob, GOLD_LIGHT)
                g.triangle(29, 6 + bob, 31, 2 + bob, 32, 6 + bob, GOLD_LIGHT)
                g.px(24, 9 + bob, CRIMSON_LIGHT)
                g.rect(19, 17 + bob, 2, 3, OUTLINE); g.rect(27, 17 + bob, 2, 3, OUTLINE)
            }
            npcId == "village_girl" -> {
                // Pastel azure dress, cream pinafore, crimson hair & ribbon
                g.shadedRect(14, 28 + bob, 20, 21, BLUE_LIGHT, BLUE_MID, BLUE_DARK)
                g.shadedRect(18, 29 + bob, 12, 16, WHITE, CREAM, EARTH_LIGHT)
                g.shadedEllipse(24, 18 + bob, 8, 9, SkinTone.SKIN_1.light, SkinTone.SKIN_1.mid, SkinTone.SKIN_1.shadow)
                g.shadedEllipse(24, 13 + bob, 10, 7, HairColor.RED.light, HairColor.RED.light, HairColor.RED.shadow)
                g.rect(19, 9 + bob, 10, 3, GOLD_MID)
                g.rect(19, 17 + bob, 2, 3, OUTLINE); g.rect(27, 17 + bob, 2, 3, OUTLINE)
                g.px(19, 17 + bob, WHITE); g.px(27, 17 + bob, WHITE)
            }
            npcId == "beach_angler" -> {
                // Straw sun hat, breezy teal shirt, bamboo fishing rod
                g.shadedRect(14, 27 + bob, 20, 18, BLUE_LIGHT, BLUE_MID, BLUE_DARK)
                g.shadedEllipse(24, 18 + bob, 8, 8, SkinTone.SKIN_2.light, SkinTone.SKIN_2.mid, SkinTone.SKIN_2.shadow)
                g.shadedEllipse(24, 12 + bob, 14, 4, LIGHTNING_LIGHT, CREAM, GOLD_DARK)
                g.shadedRect(18, 7 + bob, 12, 5, CREAM, GOLD_MID, GOLD_DARK)
                g.rect(19, 17 + bob, 2, 2, OUTLINE); g.rect(27, 17 + bob, 2, 2, OUTLINE)
                g.line(38, 44 + bob, 45, 10 + bob, BROWN_LIGHT)
                g.line(45, 10 + bob, 45, 32 + bob, WHITE)
            }
            npcId == "pendekar_tengkorak" -> {
                // Easter Egg Skeletal Swordsman: tattered obsidian samurai haori, bone ribcage/skull, glowing crimson eyes & steel katana
                g.shadedRect(13, 27 + bob, 22, 22, DARK_MID, DARK_SHADOW, OUTLINE)
                g.rect(19, 29 + bob, 10, 14, WHITE)
                g.rect(19, 32 + bob, 10, 1, OUTLINE)
                g.rect(19, 35 + bob, 10, 1, OUTLINE)
                g.rect(19, 38 + bob, 10, 1, OUTLINE)
                g.rect(16, 41 + bob, 16, 2, CRIMSON_MID) // crimson sash
                // Bone skull head + jaw + glowing eye sockets
                g.shadedEllipse(24, 16 + bob, 8, 8, WHITE, CREAM, EARTH_LIGHT)
                g.shadedRect(19, 21 + bob, 10, 5, CREAM, EARTH_LIGHT, EARTH_MID)
                g.rect(20, 24 + bob, 8, 1, OUTLINE)
                g.rect(18, 15 + bob, 4, 3, OUTLINE); g.rect(26, 15 + bob, 4, 3, OUTLINE)
                g.rect(19, 16 + bob, 2, 2, CRIMSON_LIGHT); g.rect(27, 16 + bob, 2, 2, CRIMSON_LIGHT)
                g.px(23, 20 + bob, OUTLINE); g.px(25, 20 + bob, OUTLINE)
                // Katana blade held diagonally
                g.thickLine(36, 44 + bob, 44, 14 + bob, 1, STEEL_LIGHT)
                g.rect(34, 41 + bob, 5, 2, GOLD_MID)
            }
            npcId == "ratakia_keeper" || npcId == "rikarisu_broker" -> {
                // Cloaked warden / demon hunter with dark hood & crimson trim
                val trim = if (npcId == "rikarisu_broker") FIRE_MID else DARK_LIGHT
                g.shadedRect(13, 27 + bob, 22, 21, DARK_MID, DARK_SHADOW, OUTLINE)
                g.rect(22, 28 + bob, 4, 18, trim)
                g.shadedEllipse(24, 17 + bob, 9, 9, DARK_MID, DARK_SHADOW, OUTLINE)
                g.ellipse(24, 19 + bob, 6, 6, SkinTone.SKIN_2.mid)
                g.rect(20, 17 + bob, 2, 2, trim); g.rect(26, 17 + bob, 2, 2, trim)
            }
            npcId.startsWith("merchant") || npcId == "rapan_trader" -> {
                // Traveling merchant / oasis trader with turban/cloak & coin satchel
                val tunic = if (npcId == "rapan_trader") FIRE_MID else DARK_MID
                g.shadedRect(14, 27 + bob, 20, 20, tunic, DARK_SHADOW, OUTLINE)
                g.rect(20, 27 + bob, 8, 19, GOLD_MID)
                g.shadedEllipse(24, 18 + bob, 8, 8, SkinTone.SKIN_2.light, SkinTone.SKIN_2.mid, SkinTone.SKIN_2.shadow)
                g.shadedEllipse(24, 10 + bob, 10, 5, CREAM, WHITE, EARTH_LIGHT)
                g.px(24, 10 + bob, CRIMSON_LIGHT)
                g.rect(19, 17 + bob, 2, 3, OUTLINE); g.rect(27, 17 + bob, 2, 3, OUTLINE)
                g.shadedEllipse(8, 36 + bob, 4, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
            }
            else -> {
                // Detailed town citizens
                val shirtLight = if (npcId.endsWith("2")) BLUE_LIGHT else GREEN_LIGHT
                val shirtMid = if (npcId.endsWith("2")) BLUE_MID else GREEN_MID
                val shirtDark = if (npcId.endsWith("2")) BLUE_DARK else GREEN_DARK
                g.shadedRect(14, 27 + bob, 20, 19, shirtLight, shirtMid, shirtDark)
                g.shadedEllipse(24, 17 + bob, 8, 9, SkinTone.SKIN_2.light, SkinTone.SKIN_2.mid, SkinTone.SKIN_2.shadow)
                g.shadedEllipse(24, 11 + bob, 9, 5, HairColor.BROWN.light, HairColor.BROWN.light, HairColor.BROWN.shadow)
                g.rect(19, 16 + bob, 2, 3, OUTLINE); g.rect(27, 16 + bob, 2, 3, OUTLINE)
                g.px(19, 16 + bob, WHITE); g.px(27, 16 + bob, WHITE)
            }
        }

        // Racial visual traits: Elf pointed ears, Demon horns, Beastman animal ears & whiskers
        when (race) {
            NpcRace.HUMAN -> {}
            NpcRace.ELF -> {
                g.triangle(15, 16 + bob, 8, 12 + bob, 15, 19 + bob, SkinTone.SKIN_1.light)
                g.triangle(33, 16 + bob, 40, 12 + bob, 33, 19 + bob, SkinTone.SKIN_1.light)
                g.px(24, 11 + bob, GREEN_LIGHT)
            }
            NpcRace.DEMON -> {
                g.triangle(17, 10 + bob, 12, 3 + bob, 20, 9 + bob, CRIMSON_DARK)
                g.triangle(31, 10 + bob, 36, 3 + bob, 28, 9 + bob, CRIMSON_DARK)
                g.px(14, 5 + bob, FIRE_MID); g.px(34, 5 + bob, FIRE_MID)
                g.px(19, 17 + bob, LIGHTNING_LIGHT); g.px(27, 17 + bob, LIGHTNING_LIGHT)
            }
            NpcRace.BEASTMAN -> {
                g.triangle(15, 12 + bob, 13, 4 + bob, 20, 9 + bob, EARTH_MID)
                g.triangle(33, 12 + bob, 35, 4 + bob, 28, 9 + bob, EARTH_MID)
                g.px(15, 7 + bob, CREAM); g.px(33, 7 + bob, CREAM)
                g.rect(22, 19 + bob, 4, 2, BROWN_DARK)
                g.px(17, 19 + bob, EARTH_DARK); g.px(30, 19 + bob, EARTH_DARK)
            }
        }

        g.addOutline()
        g.addGroundShadow(24, 58, 13, 3)
        return g.toImageBitmap()
    }

    fun drawMountedHero(
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        frame: Int,
        appearance: CharacterAppearance = CharacterAppearance()
    ): ImageBitmap {
        val g = PixelGrid(64, 56)
        val f = ((frame % 4) + 4) % 4
        val gallopBob = if (f == 1 || f == 2) -1 else 0
        val legSpread = when (f) {
            0 -> -4
            1 -> 0
            2 -> 4
            else -> 1
        }

        val (tunicLight, tunicMid, tunicDark) = if (appearance.outfitStyle != OutfitStyle.DEFAULT) {
            Triple(appearance.outfitStyle.lightHex, appearance.outfitStyle.midHex, appearance.outfitStyle.darkHex)
        } else {
            when (path) {
                HeroPath.SWORD -> Triple(CRIMSON_LIGHT, CRIMSON_MID, CRIMSON_DARK)
                HeroPath.MAGIC -> Triple(BLUE_LIGHT, BLUE_MID, BLUE_DARK)
                HeroPath.SUPPORT -> Triple(EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                HeroPath.ASSASSIN -> Triple(DARK_LIGHT, CHARCOAL_ARMOR, DARK_SHADOW)
                HeroPath.ARCHER -> Triple(GREEN_LIGHT, GREEN_MID, GREEN_DARK)
                HeroPath.BANDIT -> Triple(FIRE_MID, BROWN_MID, CRIMSON_DARK)
                HeroPath.ROYAL_GUARD -> Triple(STEEL_LIGHT, GOLD_MID, STEEL_DARK)
            }
        }

        // Galloping horse tail
        g.thickLine(8, 28 + gallopBob, 3, 33 + gallopBob + (f % 2), 2, BROWN_DARK)
        // Horse legs (front & back animated stride)
        g.rect(16 + legSpread, 38 + gallopBob, 4, 12, BROWN_DARK)
        g.rect(22 - legSpread, 39 + gallopBob, 4, 11, BROWN_MID)
        g.rect(39 - legSpread, 38 + gallopBob, 4, 12, BROWN_DARK)
        g.rect(45 + legSpread, 37 + gallopBob, 4, 12, BROWN_MID)
        // Horse hooves
        g.rect(16 + legSpread, 48 + gallopBob, 4, 2, CHARCOAL_ARMOR)
        g.rect(45 + legSpread, 47 + gallopBob, 4, 2, CHARCOAL_ARMOR)

        // Horse body, neck & head (facing right)
        g.shadedEllipse(31, 31 + gallopBob, 16, 8, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(40, 17 + gallopBob, 9, 14, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(43, 14 + gallopBob, 14, 8, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.triangle(45, 14 + gallopBob, 46, 9 + gallopBob, 49, 14 + gallopBob, BROWN_MID)
        g.rect(40, 18 + gallopBob, 2, 9, CHARCOAL_ARMOR) // flowing mane
        g.rect(52, 16 + gallopBob, 2, 2, OUTLINE) // eye
        g.rect(48, 17 + gallopBob, 8, 2, GOLD_MID) // golden bridle

        // Golden Royal Courier Saddle
        g.shadedRect(24, 23 + gallopBob, 13, 6, GOLD_LIGHT, GOLD_MID, BROWN_DARK)

        // Hero Rider sitting in saddle
        val ry = gallopBob
        g.shadedRect(25, 12 + ry, 11, 12, tunicLight, tunicMid, tunicDark)
        g.shadedRect(26, 22 + ry, 5, 8, BROWN_DARK, BROWN_MID, OUTLINE)
        g.shadedEllipse(31, 7 + ry, 6, 6, skin.light, skin.mid, skin.shadow)
        g.shadedEllipse(31, 3 + ry, 7, 4, hair.light, hair.light, hair.shadow)
        if (appearance.hairStyle == HairStyle.LONG || appearance.hairStyle == HairStyle.PONYTAIL || appearance.hairStyle == HairStyle.BRAIDED) {
            g.rect(23, 5 + ry, 4, 9, hair.shadow)
        } else if (appearance.hairStyle == HairStyle.SPIKY) {
            g.triangle(28, 2 + ry, 31, -1 + ry, 34, 2 + ry, hair.light)
        }
        g.rect(33, 7 + ry, 2, 2, OUTLINE)
        g.px(33, 7 + ry, WHITE)
        if (appearance.accessory == HeroAccessory.HEADBAND) {
            g.rect(26, 4 + ry, 10, 2, GOLD_MID)
        } else if (appearance.accessory == HeroAccessory.GLASSES) {
            g.rect(32, 6 + ry, 4, 3, WATER_HIGHLIGHT)
        } else if (appearance.accessory == HeroAccessory.SCARF) {
            g.rect(26, 11 + ry, 10, 2, CRIMSON_MID)
        } else if (appearance.accessory == HeroAccessory.SHOULDER_GUARD) {
            g.shadedRect(26, 11 + ry, 5, 4, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
        }
        // Cape fluttering behind
        val capeColor = if (appearance.accessory == HeroAccessory.CAPE && tunicMid != CRIMSON_MID) CRIMSON_DARK else tunicDark
        g.triangle(25, 13 + ry, 14, 18 + ry + (f % 2), 25, 22 + ry, capeColor)

        g.addOutline()
        g.addGroundShadow(31, 51, 20, 3)
        return g.toImageBitmap()
    }

    fun drawMonster(
        monsterId: String,
        frame: Int,
        bossPhase: Int = 1,
        animState: EnemyAnimState = EnemyAnimState.IDLE,
        facing: Direction = Direction.DOWN
    ): ImageBitmap {
        return when (monsterId) {
            "slime" -> PixelMonsterSpritesLowMid.drawSlime(
                MINT_LIGHT, MINT_MID, MINT_DARK, MINT_HIGHLIGHT, frame, animState
            )
            "water_slime" -> PixelMonsterSpritesLowMid.drawSlime(
                BLUE_LIGHT, BLUE_MID, BLUE_DARK, WATER_HIGHLIGHT, frame, animState
            )
            "giant_bat" -> PixelMonsterSpritesLowMid.drawGiantBat(frame, animState, facing)
            "assault_dog" -> PixelMonsterSpritesLowMid.drawAssaultDog(frame, animState, facing)
            "forest_wolf" -> PixelMonsterSpritesLowMid.drawForestWolf(frame, animState, facing)
            "goblin" -> PixelMonsterSpritesLowMid.drawGoblin(frame, animState, facing)
            "wild_boar" -> PixelMonsterSpritesLowMid.drawWildBoar(64, 48, false, frame, animState, facing)
            "terminate_boar" -> PixelMonsterSpritesLowMid.drawWildBoar(80, 64, true, frame, animState, facing)
            "orc_warrior" -> PixelMonsterSpritesLowMid.drawOrcWarrior(frame, animState, facing)
            "poison_spider" -> PixelMonsterSpritesHighBoss.drawPoisonSpider(frame, animState, facing)
            "red_leaf_tiger" -> PixelMonsterSpritesHighBoss.drawRedLeafTiger(frame, animState, facing)
            "dark_mage" -> PixelMonsterSpritesHighBoss.drawDarkMage(frame, animState, facing)
            "karentosaurus" -> PixelMonsterSpritesHighBoss.drawKarentosaurus(frame, animState, facing)
            "iron_golem" -> PixelMonsterSpritesHighBoss.drawIronGolem(frame, animState, facing)
            "red_dragon" -> PixelMonsterSpritesHighBoss.drawDragon(144, 112, FIRE_LIGHT, FIRE_MID, FIRE_DARK, frame, animState, facing)
            "ancient_wyrm" -> PixelMonsterSpritesHighBoss.drawDragon(192, 144, GOLD_LIGHT, GOLD_MID, EARTH_DARK, frame, animState, facing)
            "gal_farion" -> PixelMonsterSpritesHighBoss.drawGalFarion(frame, bossPhase, animState, facing)
            "laplace_fragment" -> PixelMonsterSpritesHighBoss.drawLaplaceFragment(frame, bossPhase, animState, facing)
            else -> PixelMonsterSpritesLowMid.drawSlime(
                MINT_LIGHT, MINT_MID, MINT_DARK, MINT_HIGHLIGHT, frame, animState
            )
        }
    }
}

