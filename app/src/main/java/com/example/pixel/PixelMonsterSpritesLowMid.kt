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
                1 -> Triple(13, 15, 23)
                2 -> Triple(17, 11, 31)
                else -> Triple(15, 13, 28)
            }
            EnemyAnimState.ATTACK -> when (frame) {
                0 -> Triple(17, 11, 31)
                1 -> Triple(18, 9, 33)
                2 -> Triple(13, 15, 25)
                else -> Triple(16, 12, 29)
            }
            EnemyAnimState.HIT -> Triple(17, 10, 32)
        }

        // Tubuh gel: baris bertingkat. Atas sempit -> tengah lebar -> bawah sedikit melebar.
        val top = cy - ry
        val h = ry * 2
        val rows = ArrayList<IntArray>()
        for (r in 0 until h) {
            val t = (r + 0.5f) / h
            val f = when {
                t < 0.25f -> 0.45f + 0.55f * (t / 0.25f)
                t < 0.7f -> 1f
                else -> 1f - 0.12f * ((t - 0.7f) / 0.3f)
            }
            val half = (rx * f + 0.5f).toInt().coerceAtLeast(2)
            rows.add(intArrayOf(top + r, cx - half, cx + half))
        }
        drawRows(g, rows, 0, 0, 1f, light, mid, dark)

        // Kilau basah bertingkat, kiri atas
        g.rect(cx - rx + 4, top + 3, 3, 1, highlight)
        g.rect(cx - rx + 3, top + 4, 2, 2, highlight)
        g.px(cx - rx + 6, top + 5, highlight)

        // Inti gelap di tengah bawah (air: inti terang)
        g.rect(cx - 3, cy + 2, 6, 3, if (isWater) highlight else dark)

        val bottom = cy + ry
        if (isWater) {
            // Riak gelombang biru muda
            g.rect(cx - rx + 5, cy - 1, 5, 1, highlight)
            g.rect(cx + rx - 9, cy + 3, 4, 1, highlight)
            g.rect(cx + 1, cy - 4, 3, 1, highlight)
            // Tetesan encer
            g.rect(cx + rx - 5, bottom - 1, 1, 3, highlight)
        } else {
            // Dua tetesan lendir menggantung dari tepi bawah
            g.rect(cx + rx - 6, bottom - 2, 2, 4, mid)
            g.rect(cx + rx - 6, bottom + 2, 2, 1, mid)
            g.rect(cx - rx + 4, bottom - 2, 2, 3, mid)
            g.rect(cx - rx + 4, bottom + 1, 2, 1, mid)
        }

        // Mata tegas (putih + pupil), HIT menyipit
        val eyeY = cy - 1
        if (anim == EnemyAnimState.HIT) {
            g.line(cx - 6, eyeY - 1, cx - 3, eyeY + 1, OUTLINE)
            g.line(cx - 6, eyeY + 1, cx - 3, eyeY - 1, OUTLINE)
            g.line(cx + 3, eyeY - 1, cx + 6, eyeY + 1, OUTLINE)
            g.line(cx + 3, eyeY + 1, cx + 6, eyeY - 1, OUTLINE)
        } else {
            val browCol = if (anim == EnemyAnimState.ATTACK && frame >= 1) FIRE_MID else OUTLINE
            g.rect(cx - 6, eyeY - 2, 3, 1, browCol)
            g.rect(cx + 3, eyeY - 2, 3, 1, browCol)
            g.rect(cx - 6, eyeY - 1, 3, 3, WHITE)
            g.rect(cx - 5, eyeY, 2, 2, OUTLINE)
            g.rect(cx + 3, eyeY - 1, 3, 3, WHITE)
            g.rect(cx + 4, eyeY, 2, 2, OUTLINE)
        }

        // Mulut kecil; saat menyerang terbuka dengan taring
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

    fun drawWildBoar(w: Int, h: Int, giant: Boolean, frame: Int, anim: EnemyAnimState, facing: Direction): ImageBitmap {
        val g = PixelGrid(w, h)
        val step = if (anim == EnemyAnimState.WALK) (if (frame % 2 == 0) 3 else -3) else 0
        val pullBack = if (anim == EnemyAnimState.ATTACK && frame <= 1) -4 else if (anim == EnemyAnimState.ATTACK) 5 else if (anim == EnemyAnimState.HIT) -3 else 0
        // Varian raksasa: silhouet sama, diskalakan 1.2x dan ditambah zirah
        val s = if (giant) 1.2f else 1f
        val ox = ((w - 64 * s) / 2f).toInt() + pullBack
        val oy = ((h - 48 * s) / 2f).toInt()
        val tuskExtra = if (giant) 3 else 0
        fun px0(x: Int): Int = (x * s).toInt() + ox
        fun py0(y: Int): Int = (y * s).toInt() + oy

        // Kaki: depan dan belakang, dua pasang, kuku gelap di bawah
        drawRows(g, legRows(16, 20, 31, 44), ox - step, oy, s, EARTH_MID, EARTH_MID, BROWN_DARK)
        drawRows(g, legRows(22, 25, 31, 44), ox + step, oy, s, EARTH_DARK, EARTH_DARK, BROWN_DARK)
        drawRows(g, legRows(36, 40, 31, 44), ox + step, oy, s, EARTH_MID, EARTH_MID, BROWN_DARK)
        drawRows(g, legRows(42, 45, 31, 44), ox - step, oy, s, EARTH_DARK, EARTH_DARK, BROWN_DARK)

        // Badan: bahu depan tinggi, punggung menurun ke pinggul (bungkuk)
        val body = listOf(
            intArrayOf(12, 34, 44), intArrayOf(13, 32, 46), intArrayOf(14, 30, 47), intArrayOf(15, 27, 47),
            intArrayOf(16, 24, 47), intArrayOf(17, 22, 46), intArrayOf(18, 19, 45), intArrayOf(19, 17, 44),
            intArrayOf(20, 15, 43), intArrayOf(21, 14, 42), intArrayOf(22, 13, 41), intArrayOf(23, 12, 40),
            intArrayOf(24, 12, 40), intArrayOf(25, 13, 40), intArrayOf(26, 14, 41), intArrayOf(27, 16, 42),
            intArrayOf(28, 18, 42), intArrayOf(29, 20, 40), intArrayOf(30, 22, 38), intArrayOf(31, 23, 36)
        )
        drawRows(g, body, ox, oy, s, EARTH_LIGHT, EARTH_MID, EARTH_DARK)

        // Duri bulu sepanjang punggung dan tengkuk
        val bristles = listOf(intArrayOf(20, 17), intArrayOf(26, 15), intArrayOf(32, 13), intArrayOf(38, 12))
        for (p in bristles) {
            val bx = p[0]
            val by = p[1]
            g.triangle(px0(bx), py0(by), px0(bx + 2), py0(by) - (4 + tuskExtra / 2), px0(bx + 4), py0(by), BROWN_DARK)
        }
        if (giant) {
            // Lempeng tulang/zirah di punggung
            g.shadedRect(px0(20), py0(14), (20 * s).toInt(), 3, WHITE, CREAM, EARTH_LIGHT)
        }

        // Telinga runcing tegak ke belakang
        g.triangle(px0(40), py0(14), px0(38), py0(10), px0(44), py0(14), BROWN_DARK)

        // Kepala berat: moncong lebar menjorok, cuping hidung gelap
        val snout = listOf(
            intArrayOf(19, 46, 52), intArrayOf(20, 46, 54), intArrayOf(21, 46, 55), intArrayOf(22, 46, 54), intArrayOf(23, 46, 52)
        )
        drawRows(g, snout, ox, oy, s, BROWN_LIGHT, BROWN_MID, BROWN_DARK)
        g.rect(px0(53), py0(20), 1, (2 * s).toInt().coerceAtLeast(1), OUTLINE)
        g.rect(px0(53), py0(22), 1, (1 * s).toInt().coerceAtLeast(1), OUTLINE)

        // Mata kecil tajam di bawah alis tebal
        g.rect(px0(45), py0(16), 4, (1 * s).toInt().coerceAtLeast(1), BROWN_DARK)
        g.rect(px0(46), py0(17), 2, (2 * s).toInt().coerceAtLeast(1), FIRE_LIGHT)

        // Rahang bawah gelap dan dua taring melengkung ke atas
        drawRows(g, listOf(intArrayOf(24, 44, 52)), ox, oy, s, BROWN_DARK, BROWN_DARK, BROWN_DARK)
        g.triangle(px0(44), py0(25), px0(45), py0(19) - tuskExtra, px0(47), py0(25), CREAM)
        g.triangle(px0(49), py0(25), px0(52), py0(18) - tuskExtra, px0(53), py0(25), WHITE)

        // Ekor pendek melengkung dengan jumbai
        val tail = listOf(intArrayOf(16, 9, 11), intArrayOf(17, 8, 11), intArrayOf(18, 8, 10), intArrayOf(19, 9, 12))
        drawRows(g, tail, ox, oy, s, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
        g.px(px0(8), py0(15), CREAM)

        if (facing == Direction.LEFT) g.flipHorizontal()
        g.addOutline()
        g.addGroundShadow(px0(32), py0(44), (20 * s).toInt(), 3)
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
