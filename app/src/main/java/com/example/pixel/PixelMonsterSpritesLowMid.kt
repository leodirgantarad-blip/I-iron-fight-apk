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

    /**
     * Gambar baris-baris blok bertingkat. Tiap baris: y, x0 (inklusif), x1 (eksklusif) dalam koordinat dasar.
     * s = faktor skala (1 = normal). Hanya rect tegas, tanpa ellipse/anti-alias/gradient.
     */
    private fun drawRows(
        g: PixelGrid,
        rows: List<IntArray>,
        dx: Int,
        dy: Int,
        s: Float,
        light: Int,
        mid: Int,
        dark: Int
    ) {
        val n = rows.size
        for ((i, row) in rows.withIndex()) {
            val ys = (row[0] * s).toInt()
            val ye = ((row[0] + 1) * s).toInt()
            val xs = (row[1] * s).toInt()
            val xe = (row[2] * s).toInt()
            if (xe <= xs || ye <= ys) continue
            val col = when {
                i < n / 3 -> light
                i < (n * 2) / 3 -> mid
                else -> dark
            }
            g.rect(xs + dx, ys + dy, xe - xs, ye - ys, col)
        }
    }

    private fun legRows(x0: Int, x1: Int, yFrom: Int, yTo: Int): List<IntArray> =
        (yFrom..yTo).map { intArrayOf(it, x0, x1) }

    /**
     * Slime v3 (approved): kubah gel tanpa kaki, puddle di dasar, tetesan, kilau basah bertingkat.
     * Aqua (highlight == WATER_HIGHLIGHT) punya riak biru muda. Tanpa ellipse/anti-alias/gradient.
     */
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
        // Tinggi kubah: berdenyut per frame, ATTACK menekan lalu melompat
        val h = if (anim == EnemyAnimState.ATTACK) {
            intArrayOf(13, 14, 15, 14)[minOf(frame, 3)]
        } else {
            intArrayOf(14, 15, 14, 15)[frame % 4]
        }
        val bottom = 36
        val top = bottom - h

        // Kubah: lebar per baris dari profil (atas sempit -> bawah lebar), tanpa kaki
        val prof = intArrayOf(4, 6, 7, 8, 9, 10, 10, 11, 11, 12, 12, 13, 13, 13, 14, 14)
        for (i in 0 until h) {
            val k = kotlin.math.round(i.toFloat() * (prof.size - 1) / (h - 1)).toInt()
            val half = prof[k]
            val frac = i.toFloat() / h
            val col = when {
                frac < 0.35f -> light
                frac < 0.75f -> mid
                else -> dark
            }
            g.rect(cx - half, top + i, 2 * half, 1, col)
        }

        // Puddle: dua baris lebar di dasar
        g.rect(cx - 15, bottom - 1, 30, 1, dark)
        g.rect(cx - 16, bottom, 32, 1, dark)

        // Tetesan menggantung dari tepi bawah
        for ((dx, ln) in listOf(-10 to 4, -3 to 2, 6 to 3, 12 to 2)) {
            g.rect(cx + dx, bottom - 1, 2, ln, mid)
            g.px(cx + dx, bottom - 1 + ln, mid)
        }

        // Kilau basah bertingkat, kiri atas
        g.rect(cx - 6, top + 2, 4, 1, highlight)
        g.rect(cx - 7, top + 3, 2, 2, highlight)

        // Inti (aqua: inti terang)
        val cyc = top + h / 2 + 1
        g.rect(cx - 2, cyc, 5, 2, if (isWater) highlight else dark)
        if (isWater) {
            // riak aqua muda, bukan garis di wajah
            g.rect(cx - 10, top + 9, 4, 1, highlight)
            g.rect(cx + 7, top + 10, 3, 1, highlight)
        }

        // Mata
        val eyeY = top + 5
        g.rect(cx - 6, eyeY, 3, 3, WHITE)
        g.rect(cx - 5, eyeY + 1, 2, 2, OUTLINE)
        g.rect(cx + 3, eyeY, 3, 3, WHITE)
        g.rect(cx + 4, eyeY + 1, 2, 2, OUTLINE)

        // Mulut: kecil; ATTACK frame >= 2 terbuka dengan taring
        val mY = eyeY + 5
        if (anim == EnemyAnimState.ATTACK && frame >= 2) {
            g.rect(cx - 3, mY, 6, 2, CRIMSON_OPEN_MOUTH)
            g.px(cx - 2, mY, WHITE)
            g.px(cx + 1, mY, WHITE)
        } else {
            g.rect(cx - 2, mY, 4, 1, OUTLINE)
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
        val dx = lunge
        val dy = crouch

        // Ekor pendek melengkung dengan jumbai
        val tail = listOf(intArrayOf(16, 3, 5), intArrayOf(17, 3, 6), intArrayOf(18, 4, 7), intArrayOf(19, 5, 8), intArrayOf(20, 7, 10), intArrayOf(21, 9, 12))
        drawRows(g, tail, dx, dy, 1f, EARTH_LIGHT, EARTH_MID, EARTH_DARK)

        // Kaki belakang (dudukan pinggul) dan depan (dada); berotot dengan cakar
        g.rect(14 + dx - stride, 30 + dy, 4, 10, EARTH_DARK)
        g.rect(19 + dx - stride, 30 + dy, 3, 10, EARTH_DARK)
        g.rect(12 + dx - stride, 40 + dy, 6, 2, EARTH_DARK)
        g.px(12 + dx - stride, 42 + dy, CREAM)
        g.px(17 + dx - stride, 42 + dy, CREAM)
        g.rect(28 + dx + stride, 30 + dy, 4, 10, EARTH_MID)
        g.rect(33 + dx + stride, 30 + dy, 3, 10, EARTH_DARK)
        g.rect(27 + dx + stride, 40 + dy, 6, 2, EARTH_DARK)
        g.px(27 + dx + stride, 42 + dy, CREAM)
        g.px(32 + dx + stride, 42 + dy, CREAM)

        // Tubuh: pinggul rendah, dada bidang di depan (baris bertingkat)
        val body = listOf(
            intArrayOf(18, 20, 36), intArrayOf(19, 17, 36), intArrayOf(20, 14, 36), intArrayOf(21, 12, 36),
            intArrayOf(22, 11, 35), intArrayOf(23, 10, 35), intArrayOf(24, 10, 34), intArrayOf(25, 10, 34),
            intArrayOf(26, 11, 35), intArrayOf(27, 13, 34), intArrayOf(28, 16, 33), intArrayOf(29, 18, 32),
            intArrayOf(30, 19, 31)
        )
        drawRows(g, body, dx, dy, 1f, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        g.rect(14 + dx, 20 + dy, 14, 1, EARTH_DARK)           // garis gelap punggung
        g.rect(28 + dx, 23 + dy, 3, 4, EARTH_LIGHT)            // dada terang

        // Kalung berduri tebal
        g.rect(26 + dx, 21 + dy, 9, 3, CHARCOAL_ARMOR)
        g.triangle(27 + dx, 21 + dy, 28 + dx, 17 + dy, 29 + dx, 21 + dy, STEEL_LIGHT)
        g.triangle(30 + dx, 21 + dy, 31 + dx, 17 + dy, 32 + dx, 21 + dy, STEEL_LIGHT)
        g.triangle(33 + dx, 21 + dy, 34 + dx, 18 + dy, 35 + dx, 21 + dy, STEEL_LIGHT)

        // Kepala dan moncong tegas
        val head = listOf(
            intArrayOf(14, 29, 37), intArrayOf(15, 28, 38), intArrayOf(16, 27, 38), intArrayOf(17, 26, 38)
        )
        drawRows(g, head, dx, dy, 1f, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        val snout = listOf(
            intArrayOf(18, 35, 43), intArrayOf(19, 36, 44), intArrayOf(20, 36, 45), intArrayOf(21, 36, 44), intArrayOf(22, 35, 41)
        )
        drawRows(g, snout, dx, dy, 1f, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        g.rect(43 + dx, 19 + dy, 1, 2, OUTLINE)                // cuping hidung
        g.rect(31 + dx, 14 + dy, 4, 1, EARTH_DARK)             // alis
        g.rect(32 + dx, 15 + dy, 2, 2, FIRE_LIGHT)             // mata tajam
        // Telinga runcing tegak
        g.triangle(27 + dx, 15 + dy, 25 + dx, 6 + dy, 31 + dx, 14 + dy, EARTH_DARK)
        g.triangle(31 + dx, 14 + dy, 35 + dx, 6 + dy, 36 + dx, 15 + dy, EARTH_MID)
        // Taring atas
        g.triangle(38 + dx, 20 + dy, 39 + dx, 23 + dy, 40 + dx, 20 + dy, WHITE)
        g.triangle(42 + dx, 20 + dy, 43 + dx, 23 + dy, 44 + dx, 20 + dy, WHITE)
        // Rahang terbuka saat menyerang
        if (anim == EnemyAnimState.ATTACK) {
            g.rect(36 + dx, 22 + dy, 7, 2, CRIMSON_OPEN_MOUTH)
            g.px(38 + dx, 23 + dy, WHITE)
            g.px(42 + dx, 23 + dy, WHITE)
        }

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
        val dx = lunge
        val dy = crouch

        // Ekor lebat menggantung ke belakang-atas
        val tail = listOf(
            intArrayOf(16, 4, 8), intArrayOf(17, 3, 9), intArrayOf(18, 2, 9), intArrayOf(19, 2, 8),
            intArrayOf(20, 3, 8), intArrayOf(21, 5, 11), intArrayOf(22, 8, 13)
        )
        drawRows(g, tail, dx, dy, 1f, STEEL_LIGHT, STEEL_MID, STEEL_DARK)

        // Kaki belakang menekuk di hock (siap melompat)
        val rearNear = legRows(14, 22, 24, 30) + listOf(
            intArrayOf(31, 16, 20), intArrayOf(32, 16, 19), intArrayOf(33, 15, 18), intArrayOf(34, 15, 18),
            intArrayOf(35, 14, 17), intArrayOf(36, 14, 17), intArrayOf(37, 14, 16), intArrayOf(38, 12, 16), intArrayOf(39, 12, 16)
        )
        drawRows(g, rearNear, dx - stride, dy, 1f, STEEL_MID, STEEL_DARK, CHARCOAL_DARK)
        g.px(12 + dx - stride, 40 + dy, CREAM)
        g.px(15 + dx - stride, 40 + dy, CREAM)
        val rearFar = legRows(19, 22, 26, 30) + listOf(intArrayOf(31, 21, 23), intArrayOf(32, 20, 22), intArrayOf(33, 19, 21), intArrayOf(34, 19, 21))
        drawRows(g, rearFar, dx + stride, dy, 1f, STEEL_DARK, CHARCOAL_DARK, CHARCOAL_DARK)

        // Badan: dada dalam, pinggang ramping (baris bertingkat)
        val body = listOf(
            intArrayOf(17, 34, 41), intArrayOf(18, 30, 41), intArrayOf(19, 24, 40), intArrayOf(20, 18, 38),
            intArrayOf(21, 15, 36), intArrayOf(22, 14, 34), intArrayOf(23, 14, 33), intArrayOf(24, 15, 31),
            intArrayOf(25, 16, 31), intArrayOf(26, 20, 32), intArrayOf(27, 24, 35), intArrayOf(28, 28, 38),
            intArrayOf(29, 31, 40), intArrayOf(30, 32, 38)
        )
        drawRows(g, body, dx, dy, 1f, STEEL_LIGHT, STEEL_MID, STEEL_DARK)

        // Kaki depan lurus berujung cakar
        g.rect(33 + dx + stride, 29 + dy, 4, 12, STEEL_MID)
        g.rect(38 + dx - stride, 29 + dy, 3, 12, STEEL_DARK)
        g.rect(31 + dx + stride, 41 + dy, 6, 2, STEEL_DARK)
        g.px(31 + dx + stride, 43 + dy, CREAM)
        g.px(36 + dx + stride, 43 + dy, CREAM)

        // Bulu tengkuk (ruff) bertingkat
        g.triangle(35 + dx, 18 + dy, 33 + dx, 13 + dy, 39 + dx, 18 + dy, STEEL_DARK)
        g.triangle(39 + dx, 17 + dy, 40 + dx, 11 + dy, 44 + dx, 16 + dy, STEEL_DARK)

        // Kepala dengan moncong meruncing dan rahang
        val head = listOf(
            intArrayOf(12, 42, 50), intArrayOf(13, 41, 51), intArrayOf(14, 40, 52), intArrayOf(15, 40, 53),
            intArrayOf(16, 40, 54), intArrayOf(17, 40, 56), intArrayOf(18, 40, 58), intArrayOf(19, 40, 59),
            intArrayOf(20, 41, 58), intArrayOf(21, 41, 56), intArrayOf(22, 41, 53)
        )
        drawRows(g, head, dx, dy, 1f, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
        // Telinga segitiga tegak
        g.triangle(41 + dx, 13 + dy, 40 + dx, 4 + dy, 46 + dx, 12 + dy, STEEL_MID)
        g.triangle(46 + dx, 13 + dy, 48 + dx, 4 + dy, 50 + dx, 12 + dy, STEEL_DARK)
        // Mata kuning menyala, alis, hidung
        g.rect(45 + dx, 14 + dy, 4, 1, CHARCOAL_DARK)
        g.rect(46 + dx, 15 + dy, 2, 2, LIGHTNING_LIGHT)
        g.rect(58 + dx, 18 + dy, 1, 2, OUTLINE)
        // Gigi
        g.px(50 + dx, 21 + dy, WHITE)
        g.px(54 + dx, 21 + dy, WHITE)
        if (anim == EnemyAnimState.ATTACK) {
            g.rect(45 + dx, 22 + dy, 9, 2, CRIMSON_OPEN_MOUTH)
            g.px(48 + dx, 22 + dy, WHITE)
            g.px(53 + dx, 22 + dy, WHITE)
        }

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

    // Babi v4 (approved): badan barel, bahu tinggi, moncong lebar tumpul, 4 kaki berkuku.
    // Baris format: y, x0, x1 (dasar 64x48). Urutan atas -> bawah.
    private val BOAR_BODY_ROWS: Array<IntArray> = arrayOf(
        intArrayOf(13, 34, 42), intArrayOf(14, 30, 45), intArrayOf(15, 26, 47), intArrayOf(16, 22, 48),
        intArrayOf(17, 18, 48), intArrayOf(18, 14, 47), intArrayOf(19, 12, 45), intArrayOf(20, 11, 43),
        intArrayOf(21, 10, 42), intArrayOf(22, 10, 41), intArrayOf(23, 11, 41), intArrayOf(24, 12, 41),
        intArrayOf(25, 14, 41), intArrayOf(26, 16, 41), intArrayOf(27, 18, 41), intArrayOf(28, 20, 41),
        intArrayOf(29, 22, 40), intArrayOf(30, 24, 38)
    )
    private val BOAR_HEAD_ROWS: Array<IntArray> = arrayOf(
        intArrayOf(17, 44, 54), intArrayOf(18, 44, 55), intArrayOf(19, 44, 56), intArrayOf(20, 44, 56),
        intArrayOf(21, 44, 56), intArrayOf(22, 44, 55), intArrayOf(23, 44, 54), intArrayOf(24, 44, 53),
        intArrayOf(25, 44, 52), intArrayOf(26, 44, 51)
    )

    fun drawWildBoar(w: Int, h: Int, giant: Boolean, frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(w, h)
        val s = if (giant) 1.2f else 1.0f
        // WALK: kaki bergantian. ATTACK: tarik lalu hantam. HIT: mundur singkat.
        val step = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 2 else -2) else 0
        val pull = when (anim) {
            EnemyAnimState.ATTACK -> if (frame <= 1) -4 else 4
            EnemyAnimState.HIT -> -3
            else -> 0
        }
        val ox = ((w - 64f * s) / 2f).toInt() + pull
        val oy = ((h - 48f * s) / 2f).toInt()
        fun sx(x: Int): Int = (x * s).toInt() + ox
        fun sy(y: Int): Int = (y * s).toInt() + oy
        fun rectB(x0: Int, y0: Int, x1: Int, y1: Int, c: Int) {
            g.rect(sx(x0), sy(y0), maxOf(1, sx(x1) - sx(x0)), maxOf(1, sy(y1) - sy(y0)), c)
        }
        fun rowsB(rs: Array<IntArray>, cl: Int, cm: Int, cd: Int) {
            val n = rs.size
            for ((i, r) in rs.withIndex()) {
                val c = when {
                    3 * i < n -> cl
                    3 * i < 2 * n -> cm
                    else -> cd
                }
                rectB(r[1], r[0], r[2], r[0] + 1, c)
            }
        }
        fun legB(x0: Int, x1: Int, dx: Int, far: Boolean) {
            val c = if (far) EARTH_DARK else EARTH_MID
            for (y in 29 until 39) {
                val inset = maxOf(0, (y - 29) / 4) // meruncing ke arah kuku
                rectB(x0 + inset + dx, y, x1 - inset + dx, y + 1, c)
            }
            rectB(x0 + dx, 39, x1 + dx, 41, BROWN_DARK) // kuku
        }

        legB(14, 20, -step, true)
        legB(23, 29, step, false)
        legB(33, 39, step, true)
        legB(41, 47, -step, false)

        rowsB(BOAR_BODY_ROWS, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        rowsB(BOAR_HEAD_ROWS, EARTH_LIGHT, EARTH_MID, EARTH_DARK)

        // Moncong lebar tumpul: kolom depan rata, dua lubang hidung
        rectB(53, 19, 56, 25, BROWN_MID)
        g.px(sx(54), sy(21), OUTLINE)
        g.px(sx(55), sy(21), OUTLINE)
        g.px(sx(54), sy(22), OUTLINE)
        g.px(sx(55), sy(22), OUTLINE)
        // Garis rahang
        rectB(44, 25, 52, 26, BROWN_DARK)

        // Duri punggung (bungkuk)
        for ((bx, by) in listOf(18 to 16, 24 to 14, 30 to 13, 36 to 12)) {
            g.triangle(sx(bx), sy(by), sx(bx + 2), sy(by) - (4 * s).toInt(), sx(bx + 4), sy(by), BROWN_DARK)
        }

        // Telinga
        g.triangle(sx(37), sy(13), sx(40), sy(8), sx(42), sy(14), BROWN_DARK)

        // Alis + mata
        rectB(44, 16, 48, 17, BROWN_DARK)
        rectB(45, 17, 47, 19, FIRE_LIGHT)

        // Dua taring melengkung dari garis rahang
        g.triangle(sx(46), sy(25), sx(47), sy(20), sx(49), sy(25), CREAM)
        g.triangle(sx(51), sy(25), sx(53), sy(21), sx(54), sy(25), WHITE)

        // Varian giant: lempeng tulang bertingkat di punggung
        if (giant) {
            for (bx in listOf(22, 28, 34)) rectB(bx, 15, bx + 4, 17, CREAM)
        }

        // Ekor dengan jambul
        rectB(8, 20, 10, 22, EARTH_DARK)
        g.px(sx(7), sy(19), CREAM)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(sx(32), sy(44), (20 * s).toInt(), 3)
        return g.toImageBitmap()
    }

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
