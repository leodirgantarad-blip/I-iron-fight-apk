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

    /**
     * Blok tubuh bertingkat: setiap baris adalah rect tegas. Sudut dipotong bertahap sebesar `cut` px.
     * Tidak memakai ellipse, anti-alias, atau gradient.
     */
    private fun beveledBody(g: PixelGrid, x: Int, y: Int, w: Int, h: Int, cut: Int, light: Int, mid: Int, dark: Int) {
        for (r in 0 until h) {
            val inset = when {
                r < cut -> cut - r
                r >= h - cut -> r - (h - cut - 1)
                else -> 0
            }
            val inner = w - inset * 2
            if (inner <= 0) continue
            val col = when {
                r < h / 3 -> light
                r < (h * 2) / 3 -> mid
                else -> dark
            }
            g.rect(x + inset, y + r, inner, 1, col)
        }
    }

    fun drawSlime(
        light: Int,
        mid: Int,
        dark: Int,
        highlight: Int,
        frame: Int,
        anim: EnemyAnimState
    ): ImageBitmap {
        val g = PixelGrid(48, 48)
        val isWater = highlight == WATER_HIGHLIGHT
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

        // Tubuh: blok bertingkat, tiga tone
        val bodyX = cx - rx
        val bodyY = cy - ry
        val cut = (rx / 5).coerceAtLeast(2)
        beveledBody(g, bodyX, bodyY, rx * 2, ry * 2, cut, light, mid, dark)

        // Kilau bertingkat di kiri atas
        g.rect(bodyX + cut, bodyY + 2, 4, 2, highlight)
        g.rect(bodyX + cut + 1, bodyY + 4, 2, 1, highlight)
        g.px(bodyX + cut + 6, bodyY + 3, highlight)

        // Inti di dalam tubuh (slime: inti gelap, air: kilau)
        g.rect(cx - 3, cy + 1, 6, 3, if (isWater) highlight else mid)
        if (isWater) {
            g.rect(cx - rx + 4, cy - 2, 3, 1, highlight)
            g.rect(cx + rx - 7, cy - 3, 3, 1, highlight)
        } else {
            // Lendir menetes dari tepi bawah
            g.rect(cx + rx - 6, cy + ry - 1, 2, 3, mid)
            g.rect(cx + rx - 5, cy + ry + 1, 1, 2, dark)
            g.rect(cx - rx + 3, cy + ry - 1, 2, 2, mid)
        }

        // Mata melengkung (HIT: menyipit)
        val eyeY = cy - 1
        if (anim == EnemyAnimState.HIT) {
            g.line(cx - 6, eyeY - 1, cx - 3, eyeY + 1, OUTLINE)
            g.line(cx - 6, eyeY + 1, cx - 3, eyeY - 1, OUTLINE)
            g.line(cx + 3, eyeY - 1, cx + 6, eyeY + 1, OUTLINE)
            g.line(cx + 3, eyeY + 1, cx + 6, eyeY - 1, OUTLINE)
        } else {
            val browCol = if (anim == EnemyAnimState.ATTACK && frame >= 1) FIRE_MID else OUTLINE
            g.px(cx - 6, eyeY + 1, OUTLINE); g.rect(cx - 5, eyeY - 1, 2, 2, browCol); g.px(cx - 3, eyeY + 1, OUTLINE)
            g.px(cx + 3, eyeY + 1, OUTLINE); g.rect(cx + 4, eyeY - 1, 2, 2, browCol); g.px(cx + 6, eyeY + 1, OUTLINE)
        }

        // Mulut: blok kecil, bertaring saat menyerang
        val mouthY = eyeY + 4
        if (anim == EnemyAnimState.ATTACK && frame >= 2) {
            g.rect(cx - 3, mouthY, 6, 2, CRIMSON_OPEN_MOUTH)
            g.px(cx - 2, mouthY, WHITE)
            g.px(cx + 1, mouthY, WHITE)
        } else {
            g.rect(cx - 2, mouthY, 4, 1, OUTLINE)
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
            EnemyAnimState.ATTACK -> if (frame <= 1) 8 else 29
            else -> if (frame % 2 == 0) 12 else 26
        }

        // Sayap membran + tulang sayap
        g.triangle(19, 20 + hoverY, 4, wingTipY, 6, wingTipY + 10, DARK_SHADOW)
        g.triangle(19, 21 + hoverY, 7, wingTipY + 2, 13, wingTipY + 8, DARK_MID)
        g.line(19, 20 + hoverY, 4, wingTipY, DARK_LIGHT)
        g.line(19, 22 + hoverY, 8, wingTipY + 6, DARK_LIGHT)
        g.triangle(29, 20 + hoverY, 44, wingTipY, 42, wingTipY + 10, DARK_SHADOW)
        g.triangle(29, 21 + hoverY, 41, wingTipY + 2, 35, wingTipY + 8, DARK_MID)
        g.line(29, 20 + hoverY, 44, wingTipY, DARK_LIGHT)
        g.line(29, 22 + hoverY, 40, wingTipY + 6, DARK_LIGHT)

        // Badan: blok bertingkat
        beveledBody(g, 19, 16 + hoverY, 10, 12, 2, DARK_LIGHT, DARK_MID, DARK_SHADOW)
        g.rect(21, 26 + hoverY, 6, 3, DARK_SHADOW)
        // Telinga runcing
        g.triangle(18, 17 + hoverY, 16, 10 + hoverY, 21, 15 + hoverY, DARK_MID)
        g.triangle(30, 17 + hoverY, 32, 10 + hoverY, 27, 15 + hoverY, DARK_MID)
        // Mata menyala, hidung, taring, cakar
        val eyeCol = if (anim == EnemyAnimState.ATTACK && frame == 1) LIGHTNING_LIGHT else FIRE_LIGHT
        g.rect(20, 21 + hoverY, 2, 2, eyeCol)
        g.rect(26, 21 + hoverY, 2, 2, eyeCol)
        g.rect(23, 24 + hoverY, 2, 1, DARK_SHADOW)
        g.rect(21, 26 + hoverY, 1, 3, WHITE)
        g.rect(26, 26 + hoverY, 1, 3, WHITE)
        g.rect(18, 28 + hoverY, 1, 2, CREAM)
        g.rect(29, 28 + hoverY, 1, 2, CREAM)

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

        // Ekor
        g.thickLine(12 + lunge, 24 + crouch, 5 + lunge, 19 + crouch, 1, EARTH_DARK)
        // Kaki
        g.rect(13 + lunge - stride, 30 + crouch, 4, 10 - crouch, EARTH_DARK)
        g.rect(27 + lunge + stride, 30 + crouch, 4, 10 - crouch, EARTH_DARK)
        g.rect(16 + lunge + stride, 31 + crouch, 4, 10 - crouch, EARTH_MID)
        g.rect(30 + lunge - stride, 31 + crouch, 4, 10 - crouch, EARTH_MID)

        // Tubuh anjing: blok otot
        beveledBody(g, 12 + lunge, 19 + crouch, 22, 13, 3, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        g.rect(28 + lunge, 22 + crouch, 3, 9, EARTH_DARK)
        // Kalung berduri
        g.rect(27 + lunge, 22 + crouch, 7, 2, CHARCOAL_ARMOR)
        g.triangle(28 + lunge, 22 + crouch, 29 + lunge, 18 + crouch, 31 + lunge, 22 + crouch, STEEL_LIGHT)
        g.triangle(31 + lunge, 22 + crouch, 32 + lunge, 18 + crouch, 34 + lunge, 22 + crouch, STEEL_LIGHT)
        // Leher dan kepala
        beveledBody(g, 28 + lunge, 13 + crouch, 10, 10, 2, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        // Telinga
        g.triangle(28 + lunge, 14 + crouch, 27 + lunge, 8 + crouch, 32 + lunge, 14 + crouch, EARTH_DARK)
        g.triangle(33 + lunge, 14 + crouch, 35 + lunge, 8 + crouch, 37 + lunge, 14 + crouch, EARTH_MID)
        // Moncong, alis, taring
        g.rect(34 + lunge, 15 + crouch, 5, 1, EARTH_DARK)
        g.shadedRect(36 + lunge, 19 + crouch, 7, 4, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        g.px(42 + lunge, 19 + crouch, OUTLINE)
        if (anim == EnemyAnimState.ATTACK) {
            g.rect(37 + lunge, 23 + crouch, 5, 2, CRIMSON_OPEN_MOUTH)
        }
        g.px(40 + lunge, 23 + crouch, WHITE)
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

        // Ekor lebat (blok)
        beveledBody(g, 4 + lunge, 19 + crouch, 12, 7, 2, STEEL_MID, STEEL_DARK, CHARCOAL_DARK)
        // Kaki
        g.rect(16 + lunge - stride, 29 + crouch, 4, 12 - crouch, STEEL_DARK)
        g.rect(37 + lunge + stride, 29 + crouch, 4, 12 - crouch, STEEL_DARK)
        g.rect(20 + lunge + stride, 30 + crouch, 5, 12 - crouch, STEEL_MID)
        g.rect(40 + lunge - stride, 30 + crouch, 5, 12 - crouch, STEEL_MID)

        // Badan, bahu, dan leher
        beveledBody(g, 16 + lunge, 18 + crouch, 26, 13, 3, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        beveledBody(g, 36 + lunge, 14 + crouch, 12, 13, 2, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        // Duri bulu di tengkuk
        g.triangle(37 + lunge, 15 + crouch, 39 + lunge, 9 + crouch, 42 + lunge, 15 + crouch, STEEL_DARK)
        g.triangle(42 + lunge, 14 + crouch, 44 + lunge, 8 + crouch, 46 + lunge, 14 + crouch, STEEL_DARK)
        // Kepala
        beveledBody(g, 44 + lunge, 11 + crouch, 10, 9, 2, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        // Telinga runcing
        g.triangle(41 + lunge, 11 + crouch, 40 + lunge, 4 + crouch, 45 + lunge, 10 + crouch, STEEL_DARK)
        g.triangle(46 + lunge, 11 + crouch, 48 + lunge, 4 + crouch, 50 + lunge, 11 + crouch, STEEL_MID)
        // Moncong dan rahang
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
     * Perampok Goblin (64x64): tubuh hijau berblok, bahu berduri, sabuk kulit, gada kayu (senjata tetap).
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

        // Kaki & sepatu kulit
        g.shadedRect(21 + recoil + stride, 47, 7, 10, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(35 + recoil - stride, 47, 7, 10, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.rect(20 + recoil + stride, 53, 8, 4, BROWN_DARK)
        g.rect(35 + recoil - stride, 53, 8, 4, BROWN_DARK)

        // Celana & sabuk kulit dengan gesper emas
        g.shadedRect(20 + recoil, 39 + bob, 24, 9, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.rect(20 + recoil, 38 + bob, 24, 3, CHARCOAL_ARMOR)
        g.rect(29 + recoil, 38 + bob, 6, 3, GOLD_MID)
        g.px(31 + recoil, 39 + bob, LIGHTNING_LIGHT)

        // Torso hijau berblok + otot dada & perut
        beveledBody(g, 23 + recoil, 19 + bob, 18, 20, 3, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(25 + recoil, 24 + bob, 6, 3, GOBLIN_GREEN_LIGHT)
        g.rect(33 + recoil, 24 + bob, 6, 3, GOBLIN_GREEN_LIGHT)
        g.rect(27 + recoil, 30 + bob, 4, 2, GOBLIN_GREEN_LIGHT)
        g.rect(33 + recoil, 30 + bob, 4, 2, GOBLIN_GREEN_LIGHT)
        g.rect(27 + recoil, 33 + bob, 4, 2, GOBLIN_GREEN_MID)
        g.rect(33 + recoil, 33 + bob, 4, 2, GOBLIN_GREEN_MID)
        g.line(26 + recoil, 24 + bob, 37 + recoil, 31 + bob, GOBLIN_GREEN_DARK)

        // Lengan kiri + pelindung pergelangan berduri
        g.shadedRect(15 + recoil, 24 + bob, 6, 12, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedRect(14 + recoil, 32 + bob, 7, 5, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)
        g.px(13 + recoil, 33 + bob, STEEL_LIGHT); g.px(13 + recoil, 36 + bob, STEEL_LIGHT)
        g.rect(16 + recoil, 38 + bob, 3, 3, GOBLIN_GREEN_MID)

        // Pauldron kanan berblok + duri + strap kuning & magenta
        beveledBody(g, 36 + recoil, 17 + bob, 13, 11, 3, STEEL_DARK, CHARCOAL_ARMOR, CHARCOAL_DARK)
        g.triangle(39 + recoil, 18 + bob, 41 + recoil, 13 + bob, 43 + recoil, 18 + bob, CREAM)
        g.triangle(44 + recoil, 19 + bob, 47 + recoil, 14 + bob, 47 + recoil, 20 + bob, CREAM)
        g.rect(36 + recoil, 24 + bob, 11, 2, LIGHTNING_MID)
        g.rect(37 + recoil, 26 + bob, 10, 2, MAGENTA_STRAP)

        // Lengan kanan + gada bergerigi (animasi serang tetap)
        val (handX, handY, clubTipX, clubTipY) = when (anim) {
            EnemyAnimState.ATTACK -> when (frame) {
                0 -> listOf(46, 26 + bob, 50, 12 + bob)
                1 -> listOf(45, 19 + bob, 40, 5 + bob)
                2 -> listOf(49, 34 + bob, 58, 44 + bob)
                else -> listOf(48, 39 + bob, 57, 52 + bob)
            }
            EnemyAnimState.HIT -> listOf(44, 29 + bob, 53, 18 + bob)
            else -> listOf(46, 35 + bob, 53, 49 + bob)
        }
        g.shadedRect(41 + recoil, 26 + bob, 6, 11, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(40 + recoil, 31 + bob, 7, 4, CHARCOAL_ARMOR)
        g.thickLine(handX + recoil, handY, clubTipX + recoil, clubTipY, 2, CLUB_DARK)
        g.thickLine(handX + recoil, handY, (handX + clubTipX) / 2 + recoil, (handY + clubTipY) / 2, 2, BROWN_MID)
        g.shadedRect(clubTipX + recoil - 4, clubTipY - 4, 8, 8, CLUB_LIGHT, CLUB_MID, CLUB_DARK)
        g.px(clubTipX + recoil - 5, clubTipY - 2, CREAM)
        g.px(clubTipX + recoil + 5, clubTipY + 1, CREAM)
        g.px(clubTipX + recoil, clubTipY + 5, CREAM)

        // Telinga panjang runcing + kepala berblok
        g.triangle(19 + recoil, 15 + bob, 7 + recoil, 11 + bob, 18 + recoil, 21 + bob, GOBLIN_GREEN_MID)
        g.triangle(45 + recoil, 15 + bob, 57 + recoil, 11 + bob, 46 + recoil, 21 + bob, GOBLIN_GREEN_MID)
        beveledBody(g, 23 + recoil, 8 + bob, 18, 16, 3, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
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

        // Kaki
        g.rect(cx - rx / 2 + pullBack - step, cy + ry - 3, 5, 9, BROWN_DARK)
        g.rect(cx + rx / 3 + pullBack + step, cy + ry - 3, 5, 9, BROWN_DARK)
        // Badan: blok bertingkat
        beveledBody(g, cx - rx + pullBack, cy - ry, rx * 2, ry * 2, (ry / 4).coerceAtLeast(2), EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        // Duri bulu di punggung
        for (bx in (cx - rx + 6) until (cx + rx - 6) step 5) {
            g.triangle(bx + pullBack, cy - ry, bx + 2 + pullBack, cy - ry - 4, bx + 4 + pullBack, cy - ry, BROWN_DARK)
        }
        if (giant) {
            // Lempeng tulang di punggung (Babi Raksasa)
            g.shadedRect(cx - 12 + pullBack, cy - ry + 2, 24, 7, WHITE, CREAM, EARTH_LIGHT)
        }
        // Moncong
        g.shadedRect(cx + rx - 3 + pullBack, cy + 1, 5, 5, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.px(cx + rx + 1 + pullBack, cy + 3, OUTLINE)
        // Taring gading (lebih besar pada varian raksasa)
        val tuskLen = if (giant) 12 else 8
        g.triangle(cx + rx - 4 + pullBack, cy + 4, cx + rx + tuskLen + pullBack, cy - 3, cx + rx + 2 + pullBack, cy + 7, CREAM)
        g.px(cx + rx + tuskLen - 1 + pullBack, cy - 2, WHITE)
        // Mata galak
        g.rect(cx + rx - 2 + pullBack, cy - 2, 3, 3, BROWN_LIGHT)
        g.px(cx + rx - 2 + pullBack, cy - 2, OUTLINE)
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
        val r = recoil
        val b = bob
        val s = stride

        // 1. LEGS: thick leather-wrapped thighs, heavy iron boots
        g.shadedRect(23 + r + s, 55, 12, 14, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(45 + r - s, 55, 12, 14, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.shadedRect(21 + r + s, 66, 16, 7, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)
        g.shadedRect(43 + r - s, 66, 16, 7, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)
        g.rect(23 + r + s, 66, 12, 1, STEEL_DARK)
        g.rect(45 + r - s, 66, 12, 1, STEEL_DARK)

        // 2. KILT / LOINCLOTH with ragged hem blocks
        g.shadedRect(22 + r, 47 + b, 36, 11, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.rect(24 + r, 57 + b, 5, 3, BROWN_DARK)
        g.rect(37 + r, 58 + b, 6, 2, BROWN_DARK)
        g.rect(50 + r, 57 + b, 5, 3, BROWN_DARK)

        // 3. BELT: iron-studded war-belt with gold buckle
        g.rect(20 + r, 44 + b, 40, 4, CHARCOAL_ARMOR)
        g.rect(20 + r, 44 + b, 40, 1, STEEL_DARK)
        g.shadedRect(36 + r, 43 + b, 8, 6, GOLD_MID, GOLD_DARK, OUTLINE)
        for (i in 0 until 4) g.px(24 + r + i * 9, 46 + b, STEEL_LIGHT)

        // 4. TORSO: hunched, blocky muscle mass (no ellipses)
        g.shadedRect(25 + r, 36 + b, 30, 9, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedRect(22 + r, 27 + b, 36, 10, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedRect(19 + r, 23 + b, 42, 5, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(39 + r, 28 + b, 2, 8, GOBLIN_GREEN_DARK)          // sternum split
        g.rect(26 + r, 30 + b, 10, 2, GOBLIN_GREEN_DARK)         // left pec seam
        g.rect(44 + r, 30 + b, 10, 2, GOBLIN_GREEN_DARK)         // right pec seam
        g.rect(31 + r, 39 + b, 5, 2, GOBLIN_GREEN_DARK)          // abs
        g.rect(44 + r, 39 + b, 5, 2, GOBLIN_GREEN_DARK)
        g.rect(38 + r, 40 + b, 4, 2, GOBLIN_GREEN_DARK)
        for (i in 0 until 14) g.rect(25 + r + i * 2, 25 + b + i, 2, 2, BROWN_DARK) // bandolier, stair-stepped

        // 5. ARMS
        g.shadedRect(12 + r, 27 + b, 9, 16, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedRect(13 + r, 42 + b, 8, 8, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedRect(11 + r, 49 + b, 11, 7, CHARCOAL_ARMOR, CHARCOAL_DARK, OUTLINE)
        g.rect(11 + r, 49 + b, 11, 1, STEEL_MID)
        g.shadedRect(58 + r, 27 + b, 9, 16, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.shadedRect(59 + r, 42 + b, 8, 8, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)

        // 6. PAULDRONS: layered steel plates, cream spikes, magenta straps
        g.shadedRect(10 + r, 21 + b, 13, 7, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        g.triangle(11 + r, 21 + b, 13 + r, 13 + b, 16 + r, 21 + b, CREAM)
        g.triangle(17 + r, 21 + b, 19 + r, 14 + b, 21 + r, 21 + b, CREAM)
        g.rect(11 + r, 26 + b, 11, 1, MAGENTA_STRAP)
        g.shadedRect(57 + r, 21 + b, 13, 7, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        g.triangle(58 + r, 21 + b, 60 + r, 13 + b, 63 + r, 21 + b, CREAM)
        g.triangle(64 + r, 21 + b, 66 + r, 15 + b, 69 + r, 21 + b, CREAM)
        g.rect(58 + r, 26 + b, 11, 1, MAGENTA_STRAP)

        // 7. CLUB: grip, handle, blocky jagged head (anim-dependent path)
        val (hx, hy, cx, cy) = when (anim) {
            EnemyAnimState.ATTACK -> when (frame) {
                0 -> listOf(61, 28 + bob, 67, 11 + bob)
                1 -> listOf(58, 18 + bob, 46, 5 + bob)  // high overhead wind-up
                2 -> listOf(64, 38 + bob, 74, 48 + bob) // heavy diagonal slash
                else -> listOf(62, 46 + bob, 73, 62 + bob)
            }
            EnemyAnimState.HIT -> listOf(58, 34 + bob, 69, 20 + bob)
            else -> listOf(60, 41 + bob, 69, 59 + bob)
        }
        g.rect(hx + r - 2, hy - 2, 5, 5, GOBLIN_GREEN_DARK)
        g.thickLine(hx + r, hy, cx + r, cy, 3, CLUB_DARK)
        g.thickLine(hx + r, hy, (hx + cx) / 2 + r, (hy + cy) / 2, 2, BROWN_MID)
        g.shadedRect(cx + r - 5, cy - 5, 10, 10, CLUB_LIGHT, CLUB_MID, CLUB_DARK)
        g.triangle(cx + r - 5, cy - 3, cx + r - 10, cy - 6, cx + r - 5, cy + 1, STEEL_LIGHT)
        g.triangle(cx + r + 5, cy + 1, cx + r + 10, cy + 4, cx + r + 5, cy - 2, STEEL_LIGHT)

        // 8. HEAD: lowered into shoulders, pointed ears, heavy jaw, tusks, iron helm
        g.rect(35 + r, 20 + b, 10, 4, GOBLIN_GREEN_DARK)                          // neck
        g.triangle(25 + r, 13 + b, 29 + r, 16 + b, 29 + r, 21 + b, GOBLIN_GREEN_MID) // ears
        g.triangle(55 + r, 16 + b, 59 + r, 13 + b, 55 + r, 21 + b, GOBLIN_GREEN_MID)
        g.shadedRect(29 + r, 11 + b, 22, 11, GOBLIN_GREEN_LIGHT, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK)
        g.rect(29 + r, 15 + b, 22, 2, GOBLIN_GREEN_DARK)                          // brow ridge
        g.rect(33 + r, 17 + b, 4, 3, FIRE_LIGHT)                                  // eyes
        g.rect(43 + r, 17 + b, 4, 3, FIRE_LIGHT)
        g.rect(38 + r, 19 + b, 4, 3, GOBLIN_GREEN_DARK)                           // nose
        g.shadedRect(30 + r, 22 + b, 20, 5, GOBLIN_GREEN_MID, GOBLIN_GREEN_DARK, OUTLINE) // jaw
        g.rect(35 + r, 24 + b, 10, 2, CRIMSON_OPEN_MOUTH)                         // open mouth
        g.triangle(33 + r, 24 + b, 35 + r, 19 + b, 37 + r, 24 + b, WHITE)         // tusks
        g.triangle(43 + r, 24 + b, 45 + r, 19 + b, 47 + r, 24 + b, WHITE)
        g.shadedRect(28 + r, 5 + b, 24, 7, STEEL_LIGHT, STEEL_MID, STEEL_DARK)    // iron helm
        g.triangle(37 + r, 5 + b, 40 + r, 1 + b, 43 + r, 5 + b, CREAM)            // helm crest
        g.rect(28 + r, 11 + b, 24, 1, CHARCOAL_DARK)                              // helm rim
        g.rect(28 + r, 10 + b, 24, 1, MAGENTA_STRAP)                              // ikat band

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(40, 72, 20, 5)
        return g.toImageBitmap()
    }

    private const val CRIMSON_OPEN_MOUTH = 0xFF9E1F28.toInt()
}
