package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.Direction
import com.example.model.EnemyAnimState
import com.example.pixel.PixelGrid.Companion.BLUE_DARK
import com.example.pixel.PixelGrid.Companion.BLUE_LIGHT
import com.example.pixel.PixelGrid.Companion.BLUE_MID
import com.example.pixel.PixelGrid.Companion.BROWN_DARK
import com.example.pixel.PixelGrid.Companion.BROWN_LIGHT
import com.example.pixel.PixelGrid.Companion.BROWN_MID
import com.example.pixel.PixelGrid.Companion.CHARCOAL_ARMOR
import com.example.pixel.PixelGrid.Companion.CHARCOAL_DARK
import com.example.pixel.PixelGrid.Companion.CLUB_DARK
import com.example.pixel.PixelGrid.Companion.CLUB_LIGHT
import com.example.pixel.PixelGrid.Companion.CLUB_MID
import com.example.pixel.PixelGrid.Companion.CREAM
import com.example.pixel.PixelGrid.Companion.DARK_LIGHT
import com.example.pixel.PixelGrid.Companion.DARK_MID
import com.example.pixel.PixelGrid.Companion.DARK_SHADOW
import com.example.pixel.PixelGrid.Companion.EARTH_DARK
import com.example.pixel.PixelGrid.Companion.EARTH_LIGHT
import com.example.pixel.PixelGrid.Companion.EARTH_MID
import com.example.pixel.PixelGrid.Companion.FIRE_LIGHT
import com.example.pixel.PixelGrid.Companion.FIRE_MID
import com.example.pixel.PixelGrid.Companion.GOBLIN_GREEN_DARK
import com.example.pixel.PixelGrid.Companion.GOBLIN_GREEN_LIGHT
import com.example.pixel.PixelGrid.Companion.GOBLIN_GREEN_MID
import com.example.pixel.PixelGrid.Companion.GOLD_DARK
import com.example.pixel.PixelGrid.Companion.GOLD_MID
import com.example.pixel.PixelGrid.Companion.LIGHTNING_LIGHT
import com.example.pixel.PixelGrid.Companion.LIGHTNING_MID
import com.example.pixel.PixelGrid.Companion.MAGENTA_STRAP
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

internal object PixelMonsterSpritesLowMid {

    fun drawSlime(
        light: Int,
        mid: Int,
        dark: Int,
        highlight: Int,
        frame: Int,
        anim: EnemyAnimState
    ): ImageBitmap {
        val g = PixelGrid(48, 48)
        val cx = when (anim) {
            EnemyAnimState.ATTACK -> if (frame >= 2) 28 else 20
            EnemyAnimState.HIT -> 21
            else -> 24
        }
        val (rx, ry, cy) = when (anim) {
            EnemyAnimState.IDLE -> when (frame % 4) {
                1 -> Triple(16, 12, 30)
                2 -> Triple(15, 13, 29)
                3 -> Triple(14, 14, 28)
                else -> Triple(15, 13, 29)
            }
            EnemyAnimState.WALK -> when (frame % 4) {
                1 -> Triple(13, 15, 23) // Hop apex
                2 -> Triple(17, 11, 31) // Landing squash
                else -> Triple(15, 13, 28)
            }
            EnemyAnimState.ATTACK -> when (frame) {
                0 -> Triple(17, 11, 31) // Compress
                1 -> Triple(18, 9, 33)  // Deep anticipation squash
                2 -> Triple(13, 15, 25) // Lunge forward
                else -> Triple(16, 12, 29)
            }
            EnemyAnimState.HIT -> Triple(17, 10, 32)
        }

        // R5-style 3-tone dome body
        g.shadedEllipse(cx, cy, rx, ry, light, mid, dark)
        // Dark base rim
        g.rect(cx - rx + 3, cy + ry - 3, (rx * 2) - 6, 3, dark)
        // Specular R5 highlight cluster top-left
        g.ellipse(cx - rx / 2 + 1, cy - ry / 2 + 1, 3, 2, highlight)
        g.px(cx - rx / 2 + 4, cy - ry / 2 + 3, highlight)
        g.px(cx - rx / 2 - 2, cy - ry / 2 + 3, highlight)

        // Curved arch eyes (R5 style!) or wince on HIT
        val eyeY = cy - 1
        if (anim == EnemyAnimState.HIT) {
            g.line(cx - 6, eyeY - 1, cx - 3, eyeY + 1, OUTLINE)
            g.line(cx - 6, eyeY + 1, cx - 3, eyeY - 1, OUTLINE)
            g.line(cx + 3, eyeY - 1, cx + 6, eyeY + 1, OUTLINE)
            g.line(cx + 3, eyeY + 1, cx + 6, eyeY - 1, OUTLINE)
        } else {
            val browCol = if (anim == EnemyAnimState.ATTACK && frame >= 1) FIRE_MID else OUTLINE
            // Curved cute/fierce arch eyes
            g.px(cx - 6, eyeY + 1, OUTLINE); g.rect(cx - 5, eyeY - 1, 2, 2, browCol); g.px(cx - 3, eyeY + 1, OUTLINE)
            g.px(cx + 3, eyeY + 1, OUTLINE); g.rect(cx + 4, eyeY - 1, 2, 2, browCol); g.px(cx + 6, eyeY + 1, OUTLINE)
        }

        g.addOutline()
        g.addGroundShadow(24, 42, 14, 3)
        return g.toImageBitmap()
    }

    fun drawGiantBat(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(48, 48)
        val hoverY = when (anim) {
            EnemyAnimState.ATTACK -> if (frame == 1) -4 else if (frame >= 2) 4 else 0
            EnemyAnimState.HIT -> -3
            else -> if (frame % 2 == 0) -2 else 2
        }
        val wingTipY = when (anim) {
            EnemyAnimState.ATTACK -> if (frame <= 1) 8 else 29 // Spread high back on windup, snap down on strike
            else -> if (frame % 2 == 0) 12 else 26
        }

        // Bat Wings (3-tone shadow membrane + ribs)
        g.triangle(19, 20 + hoverY, 4, wingTipY, 6, wingTipY + 10, DARK_SHADOW)
        g.triangle(19, 21 + hoverY, 7, wingTipY + 2, 13, wingTipY + 8, DARK_MID)
        g.line(19, 20 + hoverY, 4, wingTipY, DARK_LIGHT)
        g.triangle(29, 20 + hoverY, 44, wingTipY, 42, wingTipY + 10, DARK_SHADOW)
        g.triangle(29, 21 + hoverY, 41, wingTipY + 2, 35, wingTipY + 8, DARK_MID)
        g.line(29, 20 + hoverY, 44, wingTipY, DARK_LIGHT)

        // Torso & Head
        g.shadedEllipse(24, 24 + hoverY, 7, 8, DARK_LIGHT, DARK_MID, DARK_SHADOW)
        // Pointed ears
        g.triangle(18, 17 + hoverY, 16, 10 + hoverY, 21, 15 + hoverY, DARK_MID)
        g.triangle(30, 17 + hoverY, 32, 10 + hoverY, 27, 15 + hoverY, DARK_MID)
        // Glowing eyes & fangs
        val eyeCol = if (anim == EnemyAnimState.ATTACK && frame == 1) LIGHTNING_LIGHT else FIRE_LIGHT
        g.rect(20, 21 + hoverY, 2, 2, eyeCol)
        g.rect(26, 21 + hoverY, 2, 2, eyeCol)
        g.rect(21, 26 + hoverY, 1, 3, WHITE)
        g.rect(26, 26 + hoverY, 1, 3, WHITE)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(24, 43, 10, 3)
        return g.toImageBitmap()
    }

    fun drawAssaultDog(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(48, 48)
        val stride = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 3 else -3) else 0
        val crouch = if (anim == EnemyAnimState.ATTACK && frame <= 1) 3 else 0
        val lunge = if (anim == EnemyAnimState.ATTACK && frame >= 2) 4 else if (anim == EnemyAnimState.HIT) -3 else 0

        // Tail
        g.thickLine(12 + lunge, 24 + crouch, 5 + lunge, 19 + crouch, 1, EARTH_DARK)
        // Legs (rear dark, front mid)
        g.rect(13 + lunge - stride, 30 + crouch, 4, 10 - crouch, EARTH_DARK)
        g.rect(27 + lunge + stride, 30 + crouch, 4, 10 - crouch, EARTH_DARK)
        g.rect(16 + lunge + stride, 31 + crouch, 4, 10 - crouch, EARTH_MID)
        g.rect(30 + lunge - stride, 31 + crouch, 4, 10 - crouch, EARTH_MID)

        // Muscular hound body
        g.shadedEllipse(23 + lunge, 26 + crouch, 11, 7, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        // Collar / ruff
        g.shadedEllipse(32 + lunge, 20 + crouch, 7, 7, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        // Ears
        g.triangle(28 + lunge, 14 + crouch, 27 + lunge, 8 + crouch, 32 + lunge, 14 + crouch, EARTH_DARK)
        g.triangle(33 + lunge, 14 + crouch, 35 + lunge, 8 + crouch, 37 + lunge, 14 + crouch, EARTH_MID)
        // Snout & fangs
        g.shadedRect(36 + lunge, 19 + crouch, 7, 4, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        g.px(42 + lunge, 19 + crouch, OUTLINE)
        if (anim == EnemyAnimState.ATTACK) {
            g.rect(37 + lunge, 23 + crouch, 5, 2, CRIMSON_OPEN_MOUTH)
            g.px(40 + lunge, 23 + crouch, WHITE)
        } else {
            g.px(40 + lunge, 23 + crouch, WHITE)
        }
        g.rect(34 + lunge, 17 + crouch, 2, 2, FIRE_LIGHT)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(24, 42, 14, 3)
        return g.toImageBitmap()
    }

    fun drawForestWolf(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(64, 48)
        val stride = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 4 else -4) else 0
        val crouch = if (anim == EnemyAnimState.ATTACK && frame <= 1) 4 else 0
        val lunge = if (anim == EnemyAnimState.ATTACK && frame >= 2) 5 else if (anim == EnemyAnimState.HIT) -4 else 0

        // Bushy wolf tail
        g.shadedEllipse(11 + lunge, 23 + crouch, 7, 4, STEEL_MID, STEEL_DARK, CHARCOAL_DARK)
        // Rear & Front Legs
        g.rect(16 + lunge - stride, 29 + crouch, 4, 12 - crouch, STEEL_DARK)
        g.rect(37 + lunge + stride, 29 + crouch, 4, 12 - crouch, STEEL_DARK)
        g.rect(20 + lunge + stride, 30 + crouch, 5, 12 - crouch, STEEL_MID)
        g.rect(40 + lunge - stride, 30 + crouch, 5, 12 - crouch, STEEL_MID)

        // Wolf Body & Mane
        g.shadedEllipse(29 + lunge, 24 + crouch, 15, 8, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        g.shadedEllipse(41 + lunge, 20 + crouch, 8, 8, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        // Head & Pointed Ears
        g.shadedEllipse(46 + lunge, 16 + crouch, 8, 6, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        g.triangle(41 + lunge, 11 + crouch, 40 + lunge, 4 + crouch, 45 + lunge, 10 + crouch, STEEL_DARK)
        g.triangle(46 + lunge, 11 + crouch, 48 + lunge, 4 + crouch, 50 + lunge, 11 + crouch, STEEL_MID)
        // Snout & Jaw
        g.shadedRect(51 + lunge, 15 + crouch, 8, 5, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        g.px(58 + lunge, 15 + crouch, OUTLINE)
        if (anim == EnemyAnimState.ATTACK) {
            g.rect(52 + lunge, 20 + crouch, 6, 3, CRIMSON_OPEN_MOUTH)
            g.px(56 + lunge, 19 + crouch, WHITE)
            g.px(53 + lunge, 19 + crouch, WHITE)
        }
        g.rect(49 + lunge, 13 + crouch, 2, 2, LIGHTNING_LIGHT)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(32, 43, 18, 4)
        return g.toImageBitmap()
    }

    /**
     * R1-Inspired Muscular Goblin Raider (64x64):
     * Bright green sculpted chest/abs, spiked charcoal shoulder pauldron with yellow/magenta straps,
     * leather belt with gold buckle, notched reddish-brown wooden club, full idle/walk/attack-anticipation/hit.
     */
    fun drawGoblin(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(64, 64)
        val bob = when (anim) {
            EnemyAnimState.IDLE -> if (frame % 4 == 1 || frame % 4 == 2) 1 else 0
            EnemyAnimState.WALK -> if (frame % 2 == 1) -2 else 0
            EnemyAnimState.ATTACK -> if (frame == 1) 2 else if (frame >= 2) -1 else 0
            EnemyAnimState.HIT -> -2
        }
        val stride = if (anim == EnemyAnimState.WALK) (if (frame % 4 == 1) 3 else if (frame % 4 == 3) -3 else 0) else 0
        val recoil = if (anim == EnemyAnimState.HIT) -3 else 0

        // Legs & Leather Boots
        g.shadedRect(21 + recoil + stride, 47, 7, 10, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(35 + recoil - stride, 47, 7, 10, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.rect(20 + recoil + stride, 53, 8, 4, BROWN_DARK)
        g.rect(35 + recoil - stride, 53, 8, 4, BROWN_DARK)

        // Trousers & Leather Belt with Gold Buckle (R1 style)
        g.shadedRect(20 + recoil, 39 + bob, 24, 9, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.rect(20 + recoil, 38 + bob, 24, 3, CHARCOAL_ARMOR)
        g.rect(29 + recoil, 38 + bob, 6, 3, GOLD_MID)
        g.px(31 + recoil, 39 + bob, LIGHTNING_LIGHT)

        // Sculpted Muscular Green Torso (3-tone chest & 4-pack abs!)
        g.shadedEllipse(32 + recoil, 29 + bob, 12, 10, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        // Pecs & Abs definition lines
        g.rect(24 + recoil, 25 + bob, 7, 4, GOBLIN_GREEN_LIGHT)
        g.rect(33 + recoil, 25 + bob, 7, 4, GOBLIN_GREEN_LIGHT)
        g.rect(27 + recoil, 31 + bob, 4, 2, GOBLIN_GREEN_LIGHT)
        g.rect(33 + recoil, 31 + bob, 4, 2, GOBLIN_GREEN_LIGHT)
        g.rect(27 + recoil, 34 + bob, 4, 2, GOBLIN_GREEN_MID)
        g.rect(33 + recoil, 34 + bob, 4, 2, GOBLIN_GREEN_MID)
        // Diagonal chest scar
        g.line(26 + recoil, 24 + bob, 37 + recoil, 31 + bob, GOBLIN_GREEN_DARK)

        // Left Muscular Arm + Charcoal Spiked Bracer
        g.shadedRect(15 + recoil, 24 + bob, 6, 12, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedRect(14 + recoil, 32 + bob, 7, 5, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)
        g.px(13 + recoil, 33 + bob, STEEL_LIGHT); g.px(13 + recoil, 36 + bob, STEEL_LIGHT)
        g.ellipse(17 + recoil, 39 + bob, 3, 3, GOBLIN_GREEN_MID)

        // Right Spiked Black Shoulder Pauldron + Yellow & Magenta Straps (R1 signature!)
        g.shadedEllipse(42 + recoil, 23 + bob, 7, 6, STEEL_DARK, CHARCOAL_ARMOR, CHARCOAL_DARK)
        g.triangle(39 + recoil, 18 + bob, 41 + recoil, 13 + bob, 43 + recoil, 18 + bob, CREAM)
        g.triangle(44 + recoil, 19 + bob, 47 + recoil, 14 + bob, 47 + recoil, 20 + bob, CREAM)
        g.rect(36 + recoil, 24 + bob, 11, 2, LIGHTNING_MID) // Yellow strap
        g.rect(37 + recoil, 26 + bob, 10, 2, MAGENTA_STRAP) // Magenta strap

        // Right Arm & Jagged Red-Brown Wooden Club (Animates clearly through anticipation -> slam!)
        val (handX, handY, clubTipX, clubTipY) = when (anim) {
            EnemyAnimState.ATTACK -> when (frame) {
                0 -> listOf(46, 26 + bob, 50, 12 + bob)          // Wind-up raising
                1 -> listOf(45, 19 + bob, 40, 5 + bob)           // Deep anticipation overhead!
                2 -> listOf(49, 34 + bob, 58, 44 + bob)          // Heavy downward swing
                else -> listOf(48, 39 + bob, 57, 52 + bob)       // Impact slam
            }
            EnemyAnimState.HIT -> listOf(44, 29 + bob, 53, 18 + bob)
            else -> listOf(46, 35 + bob, 53, 49 + bob)
        }
        g.shadedRect(41 + recoil, 26 + bob, 6, 11, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(40 + recoil, 31 + bob, 7, 4, CHARCOAL_ARMOR)
        // Club shaft & spiked club head
        g.thickLine(handX + recoil, handY, clubTipX + recoil, clubTipY, 2, CLUB_DARK)
        g.thickLine(handX + recoil, handY, (handX + clubTipX) / 2 + recoil, (handY + clubTipY) / 2, 2, BROWN_MID)
        g.shadedEllipse(clubTipX + recoil, clubTipY, 5, 5, CLUB_LIGHT, CLUB_MID, CLUB_DARK)
        // Club notches / spikes
        g.px(clubTipX + recoil - 5, clubTipY - 2, CREAM)
        g.px(clubTipX + recoil + 5, clubTipY + 1, CREAM)
        g.px(clubTipX + recoil, clubTipY + 5, CREAM)

        // Wide Pointed Goblin Ears & Sculpted Fierce Head
        g.triangle(19 + recoil, 15 + bob, 7 + recoil, 11 + bob, 18 + recoil, 21 + bob, GOBLIN_GREEN_MID)
        g.triangle(45 + recoil, 15 + bob, 57 + recoil, 11 + bob, 46 + recoil, 21 + bob, GOBLIN_GREEN_MID)
        g.shadedEllipse(32 + recoil, 16 + bob, 10, 9, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        // Brow, Yellow-Amber Eyes & Long Nose
        val eyeCol = if (anim == EnemyAnimState.ATTACK && frame == 1) FIRE_LIGHT else LIGHTNING_LIGHT
        g.rect(25 + recoil, 15 + bob, 4, 2, eyeCol)
        g.rect(35 + recoil, 15 + bob, 4, 2, eyeCol)
        g.px(26 + recoil, 15 + bob, OUTLINE); g.px(36 + recoil, 15 + bob, OUTLINE)
        g.shadedRect(30 + recoil, 16 + bob, 4, 5, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(27 + recoil, 22 + bob, 10, 2, GOBLIN_GREEN_DARK)
        g.px(28 + recoil, 21 + bob, WHITE); g.px(35 + recoil, 21 + bob, WHITE)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(32, 57, 16, 4)
        return g.toImageBitmap()
    }

    fun drawWildBoar(w: Int, h: Int, giant: Boolean, frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(w, h)
        val cx = w / 2; val cy = h / 2 + 2
        val rx = if (giant) 26 else 18
        val ry = if (giant) 15 else 10
        val step = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 3 else -3) else 0
        val pullBack = if (anim == EnemyAnimState.ATTACK && frame <= 1) -4 else if (anim == EnemyAnimState.ATTACK) 5 else if (anim == EnemyAnimState.HIT) -3 else 0

        // Legs
        g.rect(cx - rx / 2 + pullBack - step, cy + ry - 3, 5, 9, BROWN_DARK)
        g.rect(cx + rx / 3 + pullBack + step, cy + ry - 3, 5, 9, BROWN_DARK)
        // Muscular boar body
        g.shadedEllipse(cx + pullBack, cy, rx, ry, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        // Bristle ridge along back
        for (bx in (cx - rx + 6) until (cx + rx - 6) step 5) {
            g.triangle(bx + pullBack, cy - ry, bx + 2 + pullBack, cy - ry - 4, bx + 4 + pullBack, cy - ry, BROWN_DARK)
        }
        if (giant) {
            // Bone crest armor plates on Terminate Boar
            g.shadedRect(cx - 12 + pullBack, cy - ry + 2, 24, 7, WHITE, CREAM, EARTH_LIGHT)
        }
        // Curved ivory tusks
        g.triangle(cx + rx - 4 + pullBack, cy + 4, cx + rx + 8 + pullBack, cy - 3, cx + rx + 2 + pullBack, cy + 7, CREAM)
        g.px(cx + rx + 7 + pullBack, cy - 2, WHITE)
        // Fierce eye & snout
        g.ellipse(cx + rx - 1 + pullBack, cy + 1, 3, 3, BROWN_LIGHT)
        g.rect(cx + rx / 2 + pullBack, cy - 4, 3, 3, FIRE_LIGHT)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(cx, cy + ry + 6, rx - 2, 4)
        return g.toImageBitmap()
    }

    /**
     * R1-Inspired Heavy Brutal Orc Warrior (80x80):
     * Hulking muscular silhouette, twin spiked pauldrons with yellow/magenta straps,
     * iron-studded leather harness, and massive jagged war-club with full anticipation & slam frames.
     */
    fun drawOrcWarrior(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(80, 80)
        val bob = when (anim) {
            EnemyAnimState.IDLE -> if (frame % 4 == 1 || frame % 4 == 2) 2 else 0
            EnemyAnimState.WALK -> if (frame % 2 == 1) -2 else 0
            EnemyAnimState.ATTACK -> if (frame == 1) 3 else if (frame >= 2) -2 else 0
            EnemyAnimState.HIT -> -3
        }
        val stride = if (anim == EnemyAnimState.WALK) (if (frame % 4 == 1) 4 else if (frame % 4 == 3) -4 else 0) else 0
        val recoil = if (anim == EnemyAnimState.HIT) -4 else 0

        // Heavy armored boots & legs
        g.shadedRect(24 + recoil + stride, 56, 10, 15, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(46 + recoil - stride, 56, 10, 15, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(22 + recoil + stride, 65, 13, 6, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)
        g.shadedRect(45 + recoil - stride, 65, 13, 6, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)

        // Kilt & Heavy War-Belt
        g.shadedRect(22 + recoil, 47 + bob, 36, 12, BROWN_MID, BROWN_DARK, OUTLINE)
        g.rect(22 + recoil, 45 + bob, 36, 4, CHARCOAL_ARMOR)
        g.shadedRect(35 + recoil, 44 + bob, 10, 6, GOLD_MID, GOLD_DARK, OUTLINE)

        // Massive Muscular Green Torso + Chest Strap
        g.shadedEllipse(40 + recoil, 33 + bob, 16, 13, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(28 + recoil, 27 + bob, 10, 6, GOBLIN_GREEN_LIGHT)
        g.rect(42 + recoil, 27 + bob, 10, 6, GOBLIN_GREEN_LIGHT)
        g.rect(33 + recoil, 36 + bob, 6, 3, GOBLIN_GREEN_LIGHT)
        g.rect(42 + recoil, 36 + bob, 6, 3, GOBLIN_GREEN_LIGHT)
        g.thickLine(26 + recoil, 24 + bob, 52 + recoil, 43 + bob, 2, BROWN_DARK)

        // Left Arm + Spiked Pauldron & Gauntlet
        g.shadedRect(15 + recoil, 28 + bob, 8, 17, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedEllipse(20 + recoil, 24 + bob, 9, 7, STEEL_MID, CHARCOAL_ARMOR, CHARCOAL_DARK)
        g.triangle(14 + recoil, 19 + bob, 16 + recoil, 12 + bob, 20 + recoil, 18 + bob, CREAM)
        g.rect(14 + recoil, 26 + bob, 11, 2, MAGENTA_STRAP)
        g.shadedRect(14 + recoil, 39 + bob, 9, 6, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)

        // Right Spiked Pauldron (R1 style straps)
        g.shadedEllipse(59 + recoil, 24 + bob, 9, 7, STEEL_MID, CHARCOAL_ARMOR, CHARCOAL_DARK)
        g.triangle(57 + recoil, 18 + bob, 60 + recoil, 10 + bob, 63 + recoil, 18 + bob, CREAM)
        g.triangle(63 + recoil, 20 + bob, 69 + recoil, 13 + bob, 67 + recoil, 22 + bob, CREAM)
        g.rect(52 + recoil, 25 + bob, 14, 2, LIGHTNING_MID)
        g.rect(53 + recoil, 27 + bob, 12, 2, MAGENTA_STRAP)

        // Right Arm & Giant Jagged War-Club
        val (hx, hy, cx, cy) = when (anim) {
            EnemyAnimState.ATTACK -> when (frame) {
                0 -> listOf(61, 28 + bob, 67, 11 + bob)
                1 -> listOf(58, 18 + bob, 46, 5 + bob)  // High overhead wind-up anticipation!
                2 -> listOf(64, 38 + bob, 74, 48 + bob) // Heavy diagonal slash
                else -> listOf(62, 46 + bob, 73, 62 + bob)
            }
            EnemyAnimState.HIT -> listOf(58, 34 + bob, 69, 20 + bob)
            else -> listOf(60, 41 + bob, 69, 59 + bob)
        }
        g.shadedRect(55 + recoil, 29 + bob, 8, 15, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.thickLine(hx + recoil, hy, cx + recoil, cy, 3, CLUB_DARK)
        g.thickLine(hx + recoil, hy, (hx + cx) / 2 + recoil, (hy + cy) / 2, 2, BROWN_MID)
        g.shadedEllipse(cx + recoil, cy, 7, 7, CLUB_LIGHT, CLUB_MID, CLUB_DARK)
        g.triangle(cx + recoil - 7, cy - 2, cx + recoil - 11, cy - 5, cx + recoil - 5, cy + 2, STEEL_LIGHT)
        g.triangle(cx + recoil + 7, cy + 1, cx + recoil + 11, cy + 4, cx + recoil + 5, cy - 2, STEEL_LIGHT)

        // Orc Head, Pointed Ears & Heavy Jaw with Tusks
        g.triangle(27 + recoil, 16 + bob, 16 + recoil, 12 + bob, 27 + recoil, 21 + bob, GOBLIN_GREEN_MID)
        g.triangle(53 + recoil, 16 + bob, 64 + recoil, 12 + bob, 53 + recoil, 21 + bob, GOBLIN_GREEN_MID)
        g.shadedEllipse(40 + recoil, 17 + bob, 11, 10, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(34 + recoil, 15 + bob, 4, 3, FIRE_LIGHT)
        g.rect(42 + recoil, 15 + bob, 4, 3, FIRE_LIGHT)
        g.triangle(33 + recoil, 25 + bob, 35 + recoil, 19 + bob, 37 + recoil, 25 + bob, WHITE)
        g.triangle(43 + recoil, 25 + bob, 45 + recoil, 19 + bob, 47 + recoil, 25 + bob, WHITE)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(40, 72, 20, 5)
        return g.toImageBitmap()
    }

    private const val CRIMSON_OPEN_MOUTH = 0xFF9E1F28.toInt()
}
