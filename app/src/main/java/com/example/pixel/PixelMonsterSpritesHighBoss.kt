package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.Direction
import com.example.model.EnemyAnimState
import com.example.pixel.PixelGrid.Companion.BLUE_LIGHT
import com.example.pixel.PixelGrid.Companion.BLUE_MID
import com.example.pixel.PixelGrid.Companion.BROWN_DARK
import com.example.pixel.PixelGrid.Companion.BROWN_MID
import com.example.pixel.PixelGrid.Companion.CHARCOAL_DARK
import com.example.pixel.PixelGrid.Companion.CREAM
import com.example.pixel.PixelGrid.Companion.CRIMSON_DARK
import com.example.pixel.PixelGrid.Companion.CRIMSON_LIGHT
import com.example.pixel.PixelGrid.Companion.CRIMSON_MID
import com.example.pixel.PixelGrid.Companion.DARK_LIGHT
import com.example.pixel.PixelGrid.Companion.DARK_MID
import com.example.pixel.PixelGrid.Companion.DARK_SHADOW
import com.example.pixel.PixelGrid.Companion.FIRE_DARK
import com.example.pixel.PixelGrid.Companion.FIRE_LIGHT
import com.example.pixel.PixelGrid.Companion.FIRE_MID
import com.example.pixel.PixelGrid.Companion.GOLD_DARK
import com.example.pixel.PixelGrid.Companion.GOLD_LIGHT
import com.example.pixel.PixelGrid.Companion.GOLD_MID
import com.example.pixel.PixelGrid.Companion.GREEN_LIGHT
import com.example.pixel.PixelGrid.Companion.GREEN_MID
import com.example.pixel.PixelGrid.Companion.LIGHTNING_LIGHT
import com.example.pixel.PixelGrid.Companion.OUTLINE
import com.example.pixel.PixelGrid.Companion.STEEL_DARK
import com.example.pixel.PixelGrid.Companion.STEEL_LIGHT
import com.example.pixel.PixelGrid.Companion.STEEL_MID
import com.example.pixel.PixelGrid.Companion.WHITE

internal object PixelMonsterSpritesHighBoss {

    fun drawPoisonSpider(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(64, 64)
        val legOff = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 4 else -4) else 0
        val rearUp = if (anim == EnemyAnimState.ATTACK && frame <= 1) -5 else if (anim == EnemyAnimState.ATTACK) 4 else 0
        val recoil = if (anim == EnemyAnimState.HIT) -3 else 0

        // 8 Articulated Legs
        for (i in 0..3) {
            val yBase = 26 + i * 5
            val swing = if (i % 2 == 0) legOff else -legOff
            val frontLift = if (i == 0) rearUp else 0
            g.thickLine(22, yBase, 8, yBase - 6 + swing + frontLift, 1, DARK_SHADOW)
            g.thickLine(8, yBase - 6 + swing + frontLift, 5, yBase + 6 + swing + frontLift, 1, DARK_MID)
            g.thickLine(42, yBase, 56, yBase - 6 - swing + frontLift, 1, DARK_SHADOW)
            g.thickLine(56, yBase - 6 - swing + frontLift, 59, yBase + 6 - swing + frontLift, 1, DARK_MID)
        }
        // Abdomen with luminous venom pattern
        g.shadedEllipse(32, 41 + recoil, 14, 12, DARK_LIGHT, DARK_MID, DARK_SHADOW)
        g.shadedEllipse(32, 40 + recoil, 7, 5, GREEN_LIGHT, GREEN_MID, DARK_SHADOW)
        // Thorax + Mandibles + Cluster Eyes
        g.shadedEllipse(32, 24 + rearUp / 2, 9, 8, DARK_LIGHT, DARK_MID, DARK_SHADOW)
        g.triangle(27, 17 + rearUp / 2, 24, 12 + rearUp / 2, 29, 15 + rearUp / 2, GREEN_LIGHT)
        g.triangle(37, 17 + rearUp / 2, 40, 12 + rearUp / 2, 35, 15 + rearUp / 2, GREEN_LIGHT)
        g.px(29, 21 + rearUp / 2, FIRE_LIGHT); g.px(35, 21 + rearUp / 2, FIRE_LIGHT)
        g.px(31, 20 + rearUp / 2, FIRE_LIGHT); g.px(33, 20 + rearUp / 2, FIRE_LIGHT)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(32, 56, 20, 4)
        return g.toImageBitmap()
    }

    fun drawRedLeafTiger(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(80, 64)
        val stride = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 4 else -4) else 0
        val crouch = if (anim == EnemyAnimState.ATTACK && frame <= 1) 4 else 0
        val lunge = if (anim == EnemyAnimState.ATTACK && frame >= 2) 6 else if (anim == EnemyAnimState.HIT) -4 else 0

        // Tail
        g.thickLine(17 + lunge, 30 + crouch, 6 + lunge, 20 + crouch + stride / 2, 2, FIRE_DARK)
        // Muscular feline legs + white paws
        g.rect(22 + lunge - stride, 41 + crouch, 5, 13 - crouch, FIRE_DARK)
        g.rect(49 + lunge + stride, 41 + crouch, 5, 13 - crouch, FIRE_DARK)
        g.rect(26 + lunge + stride, 42 + crouch, 6, 13 - crouch, FIRE_MID)
        g.rect(53 + lunge - stride, 42 + crouch, 6, 13 - crouch, FIRE_MID)
        // Body + stripes + emerald leaf crest
        g.shadedEllipse(38 + lunge, 33 + crouch, 21, 11, FIRE_LIGHT, FIRE_MID, FIRE_DARK)
        for (sx in 23..51 step 6) {
            g.rect(sx + lunge, 24 + crouch, 2, 12, FIRE_DARK)
        }
        g.shadedEllipse(36 + lunge, 24 + crouch, 6, 4, GREEN_LIGHT, GREEN_MID, CHARCOAL_DARK)
        // Head, ears, whiskers, fangs
        g.shadedEllipse(58 + lunge, 24 + crouch, 10, 9, FIRE_LIGHT, FIRE_MID, FIRE_DARK)
        g.triangle(51 + lunge, 17 + crouch, 50 + lunge, 10 + crouch, 56 + lunge, 15 + crouch, FIRE_DARK)
        g.triangle(60 + lunge, 17 + crouch, 64 + lunge, 10 + crouch, 66 + lunge, 17 + crouch, FIRE_MID)
        g.rect(63 + lunge, 24 + crouch, 7, 5, CREAM)
        if (anim == EnemyAnimState.ATTACK) {
            g.rect(64 + lunge, 28 + crouch, 5, 3, CRIMSON_DARK)
            g.px(67 + lunge, 27 + crouch, WHITE)
        }
        g.rect(61 + lunge, 21 + crouch, 3, 2, LIGHTNING_LIGHT)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(40, 56, 24, 5)
        return g.toImageBitmap()
    }

    fun drawDarkMage(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(64, 80)
        val floatY = if (anim == EnemyAnimState.HIT) -3 else if (frame % 2 == 0) 0 else -2
        val recoil = if (anim == EnemyAnimState.HIT) -3 else 0

        // Flowing hooded dark cloak
        g.shadedEllipse(32 + recoil, 48 + floatY, 17, 23, DARK_MID, DARK_SHADOW, OUTLINE)
        g.shadedEllipse(32 + recoil, 46 + floatY, 12, 19, DARK_LIGHT, DARK_MID, DARK_SHADOW)
        // Hood & shadow face
        g.shadedEllipse(32 + recoil, 22 + floatY, 11, 12, DARK_LIGHT, DARK_MID, DARK_SHADOW)
        g.ellipse(32 + recoil, 24 + floatY, 7, 7, OUTLINE)
        // Glowing violet eyes
        val eyeCol = if (anim == EnemyAnimState.ATTACK && frame >= 1) WHITE else DARK_LIGHT
        g.rect(28 + recoil, 23 + floatY, 3, 2, eyeCol)
        g.rect(35 + recoil, 23 + floatY, 3, 2, eyeCol)

        // Arcane Staff (raised high during Attack Anticipation!)
        val staffLift = if (anim == EnemyAnimState.ATTACK && frame <= 1) -10 else if (anim == EnemyAnimState.ATTACK) -4 else 0
        g.thickLine(48 + recoil, 68 + floatY, 48 + recoil, 20 + floatY + staffLift, 2, BROWN_DARK)
        val orbR = if (anim == EnemyAnimState.ATTACK && frame == 1) 8 else 6
        g.shadedEllipse(48 + recoil, 17 + floatY + staffLift, orbR, orbR, WHITE, DARK_LIGHT, DARK_MID)
        if (anim == EnemyAnimState.ATTACK && frame >= 1) {
            g.ellipse(48 + recoil, 17 + floatY + staffLift, 3, 3, WHITE)
        }

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(32, 73, 15, 4)
        return g.toImageBitmap()
    }

    fun drawKarentosaurus(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(112, 80)
        val step = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 4 else -4) else 0
        val headPull = if (anim == EnemyAnimState.ATTACK && frame <= 1) -5 else if (anim == EnemyAnimState.ATTACK) 7 else 0

        // Heavy spiked tail
        g.shadedEllipse(24, 46, 20, 9, FIRE_MID, FIRE_DARK, CRIMSON_DARK)
        // Thick hind legs
        g.shadedRect(42 - step, 55, 11, 18, FIRE_MID, FIRE_DARK, CRIMSON_DARK)
        g.shadedRect(62 + step, 55, 11, 18, FIRE_MID, FIRE_DARK, CRIMSON_DARK)
        // Reptilian torso & dorsal plates
        g.shadedEllipse(56, 42, 24, 17, FIRE_LIGHT, FIRE_MID, FIRE_DARK)
        for (pxX in 34..68 step 8) {
            g.triangle(pxX, 26, pxX + 4, 18, pxX + 8, 26, CREAM)
        }
        // Tiny clawed forelimb
        g.thickLine(72, 43, 81, 48, 2, FIRE_DARK)
        // Giant Skull & Jaws (snaps wide open on anticipation!)
        val jawDrop = if (anim == EnemyAnimState.ATTACK && frame == 1) 6 else 2
        g.shadedEllipse(84 + headPull, 25, 16, 11, FIRE_LIGHT, FIRE_MID, FIRE_DARK)
        g.shadedRect(79 + headPull, 33 + jawDrop, 18, 6, FIRE_MID, FIRE_DARK, CRIMSON_DARK)
        for (tx in 81..95 step 4) {
            g.px(tx + headPull, 33, WHITE)
            g.px(tx + headPull, 33 + jawDrop - 1, WHITE)
        }
        g.rect(86 + headPull, 20, 4, 3, LIGHTNING_LIGHT)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(56, 74, 32, 5)
        return g.toImageBitmap()
    }

    fun drawIronGolem(frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(80, 112)
        val stomp = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 3 else -3) else 0
        val armLift = if (anim == EnemyAnimState.ATTACK && frame <= 1) -18 else if (anim == EnemyAnimState.ATTACK) 12 else 0
        val recoil = if (anim == EnemyAnimState.HIT) -3 else 0

        // Pillar Legs
        g.shadedRect(20 + recoil, 74 + stomp, 15, 29, STEEL_MID, STEEL_DARK, CHARCOAL_DARK)
        g.shadedRect(45 + recoil, 74 - stomp, 15, 29, STEEL_MID, STEEL_DARK, CHARCOAL_DARK)
        // Massive Armored Torso
        g.shadedRect(15 + recoil, 29, 50, 46, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        // Glowing Elemental Core (flares during attack windup!)
        val coreR = if (anim == EnemyAnimState.ATTACK && frame >= 1) 11 else 8
        g.shadedEllipse(40 + recoil, 50, coreR, coreR, LIGHTNING_LIGHT, FIRE_MID, CRIMSON_MID)
        // Broad Block Head & Visor
        g.shadedRect(27 + recoil, 10, 26, 19, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        g.rect(31 + recoil, 17, 18, 4, FIRE_LIGHT)
        // Heavy Hammer Arms
        g.shadedRect(3 + recoil, 32 + armLift, 12, 38, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        g.shadedRect(65 + recoil, 32 + armLift, 12, 38, STEEL_LIGHT, STEEL_MID, STEEL_DARK)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(40, 105, 24, 5)
        return g.toImageBitmap()
    }

    fun drawDragon(
        w: Int,
        h: Int,
        light: Int,
        mid: Int,
        dark: Int,
        frame: Int,
        anim: EnemyAnimState,
        facing: Direction
    ): ImageBitmap {
        val g = PixelGrid(w, h)
        val cx = w / 2; val cy = h / 2 + 6
        val wingLift = when (anim) {
            EnemyAnimState.ATTACK -> if (frame <= 1) -20 else 12
            else -> if (frame % 2 == 0) -12 else 8
        }
        // Wide Detailed Wings
        g.shadedEllipse(cx - w / 4, cy - 12 + wingLift, w / 5, h / 5, mid, dark, CHARCOAL_DARK)
        g.shadedEllipse(cx + w / 4, cy - 12 + wingLift, w / 5, h / 5, mid, dark, CHARCOAL_DARK)
        g.shadedEllipse(cx - w / 4, cy - 14 + wingLift, w / 8, h / 8, light, mid, dark)
        g.shadedEllipse(cx + w / 4, cy - 14 + wingLift, w / 8, h / 8, light, mid, dark)
        // Tail & Body
        g.shadedEllipse(cx - w / 5, cy + h / 4, w / 7, h / 11, mid, dark, CHARCOAL_DARK)
        g.shadedEllipse(cx, cy + 8, w / 7, h / 5, light, mid, dark)
        g.shadedEllipse(cx, cy + 10, w / 11, h / 7, CREAM, GOLD_MID, dark)
        // Neck & Horned Head
        g.shadedEllipse(cx, cy - h / 5, w / 10, h / 8, light, mid, dark)
        g.triangle(cx - 12, cy - h / 4, cx - 18, cy - h / 2 + 12, cx - 4, cy - h / 4, CREAM)
        g.triangle(cx + 12, cy - h / 4, cx + 18, cy - h / 2 + 12, cx + 4, cy - h / 4, CREAM)
        g.rect(cx - 7, cy - h / 5, 4, 4, LIGHTNING_LIGHT)
        g.rect(cx + 3, cy - h / 5, 4, 4, LIGHTNING_LIGHT)
        if (anim == EnemyAnimState.ATTACK && frame == 1) {
            // Throat fire charge glow!
            g.ellipse(cx, cy - h / 7, 8, 6, FIRE_LIGHT)
        }

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(cx, h - 8, w / 4, 6)
        return g.toImageBitmap()
    }

    /**
     * Boss 01 — Gal Farion (192x192): Gold-armored Sword Champion with full Anticipation & Greatsword Slam!
     */
    fun drawGalFarion(frame: Int, phase: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(192, 192)
        val bob = if (anim == EnemyAnimState.IDLE && frame % 2 == 1) 2 else if (anim == EnemyAnimState.WALK && frame % 2 == 1) -3 else 0

        if (phase >= 2) {
            val auraCol = if (phase == 2) BLUE_LIGHT else FIRE_MID
            val auraRim = if (phase == 2) BLUE_MID else CRIMSON_LIGHT
            g.ellipse(96, 108 + bob, 62, 74, auraRim)
            g.ellipse(96, 108 + bob, 52, 64, auraCol)
        }

        // Deep Red Cape
        g.shadedEllipse(96, 118 + bob, 44, 52, CRIMSON_LIGHT, CRIMSON_MID, CRIMSON_DARK)

        // Golden Greaves
        val stride = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 6 else -6) else 0
        g.shadedRect(68 + stride, 134 + bob, 20, 44, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
        g.shadedRect(104 - stride, 134 + bob, 20, 44, GOLD_LIGHT, GOLD_MID, GOLD_DARK)

        // Golden Armor & Pauldrons
        g.shadedRect(64, 72 + bob, 64, 64, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
        g.shadedEllipse(54, 82 + bob, 18, 14, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
        g.shadedEllipse(138, 82 + bob, 18, 14, GOLD_LIGHT, GOLD_MID, GOLD_DARK)

        // Helmet & Visor
        g.shadedEllipse(96, 48 + bob, 20, 22, GOLD_LIGHT, GOLD_MID, GOLD_DARK)
        g.rect(82, 46 + bob, 28, 7, OUTLINE)
        val eyeCol = if (phase >= 3 || (anim == EnemyAnimState.ATTACK && frame == 1)) FIRE_LIGHT else BLUE_LIGHT
        g.rect(86, 48 + bob, 6, 3, eyeCol)
        g.rect(100, 48 + bob, 6, 3, eyeCol)

        // Greatsword Pose (Anticipation raises blade overhead, Strike slams downward!)
        when {
            anim == EnemyAnimState.ATTACK && frame <= 1 -> {
                // Raised high above head in clear anticipation!
                g.thickLine(132, 78 + bob, 92, 16 + bob, 7, STEEL_LIGHT)
                g.rect(120, 74 + bob, 28, 8, GOLD_MID)
            }
            anim == EnemyAnimState.ATTACK && frame >= 2 -> {
                // Wide forward cleave!
                g.thickLine(134, 96 + bob, 178, 148 + bob, 7, STEEL_LIGHT)
                g.rect(122, 92 + bob, 28, 8, GOLD_MID)
            }
            else -> {
                g.rect(144, 34 + bob, 14, 110, STEEL_LIGHT)
                g.rect(151, 34 + bob, 7, 110, STEEL_MID)
                g.rect(128, 138 + bob, 44, 10, GOLD_MID)
                g.rect(146, 148 + bob, 10, 22, BROWN_MID)
            }
        }

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(96, 181, 46, 9)
        return g.toImageBitmap()
    }

    /**
     * Boss 02 — Laplace Fragment (256x256): Four-armed entity with full Attack charge & Strike!
     */
    fun drawLaplaceFragment(frame: Int, phase: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(256, 256)
        val hover = if (anim == EnemyAnimState.HIT) -6 else if (frame % 2 == 0) 0 else -4

        if (phase >= 2) {
            val wingCol = if (phase >= 3) DARK_LIGHT else DARK_MID
            g.ellipse(62, 100 + hover, 48, 34, DARK_SHADOW)
            g.ellipse(194, 100 + hover, 48, 34, DARK_SHADOW)
            g.ellipse(66, 98 + hover, 36, 22, wingCol)
            g.ellipse(190, 98 + hover, 36, 22, wingCol)
        }
        if (phase >= 3) {
            g.ellipse(128, 128 + hover, 70, 92, DARK_LIGHT)
        }

        g.shadedEllipse(128, 178 + hover, 34, 52, DARK_MID, DARK_SHADOW, OUTLINE)
        g.shadedRect(96, 86 + hover, 64, 72, DARK_LIGHT, DARK_MID, DARK_SHADOW)

        val armLift = if (anim == EnemyAnimState.ATTACK && frame <= 1) -26 else if (anim == EnemyAnimState.ATTACK) 18 else 0
        g.thickLine(96, 98 + hover, 46, 70 + hover + armLift, 4, DARK_LIGHT)
        g.ellipse(46, 70 + hover + armLift, 9, 9, if (anim == EnemyAnimState.ATTACK) WHITE else DARK_LIGHT)
        g.thickLine(160, 98 + hover, 210, 70 + hover + armLift, 4, DARK_LIGHT)
        g.ellipse(210, 70 + hover + armLift, 9, 9, if (anim == EnemyAnimState.ATTACK) WHITE else DARK_LIGHT)
        g.thickLine(96, 130 + hover, 42, 152 + hover, 4, DARK_MID)
        g.ellipse(42, 152 + hover, 8, 8, DARK_LIGHT)
        g.thickLine(160, 130 + hover, 214, 152 + hover, 4, DARK_MID)
        g.ellipse(214, 152 + hover, 8, 8, DARK_LIGHT)

        g.shadedEllipse(128, 56 + hover, 22, 26, DARK_LIGHT, DARK_MID, DARK_SHADOW)
        g.rect(116, 56 + hover, 6, 4, WHITE)
        g.rect(134, 56 + hover, 6, 4, WHITE)

        val crystalW = if (anim == EnemyAnimState.ATTACK && frame >= 1) 18 else 14
        g.ellipse(128, 118 + hover, crystalW, crystalW + 6, DARK_LIGHT)
        g.ellipse(128, 118 + hover, crystalW - 6, crystalW - 2, WHITE)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(128, 240, 44, 9)
        return g.toImageBitmap()
    }
}
