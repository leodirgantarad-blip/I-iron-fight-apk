package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
import com.example.model.Direction
import com.example.model.ElementType
import com.example.model.GameItem
import com.example.model.ItemCategory
import com.example.model.TileType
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
import com.example.pixel.PixelGrid.Companion.LIGHTNING_DARK
import com.example.pixel.PixelGrid.Companion.LIGHTNING_LIGHT
import com.example.pixel.PixelGrid.Companion.LIGHTNING_MID
import com.example.pixel.PixelGrid.Companion.OUTLINE
import com.example.pixel.PixelGrid.Companion.STEEL_DARK
import com.example.pixel.PixelGrid.Companion.STEEL_LIGHT
import com.example.pixel.PixelGrid.Companion.STEEL_MID
import com.example.pixel.PixelGrid.Companion.WATER_HIGHLIGHT
import com.example.pixel.PixelGrid.Companion.WHITE

// ---- Kompilasi 3: konstanta warna dan helper privat (hanya dipakai file ini) ----
private const val DUNGEON_TILE_LIGHT = 0xFF4A454E.toInt()
private const val DUNGEON_TILE_DARK = 0xFF1C191F.toInt()
private const val WARM_DARK = 0xFF2E2016.toInt()
private const val WARM_MID = 0xFF5C4030.toInt()
private const val WARM_GLOW = 0xFF4A3424.toInt()
private const val WARM_HOT = 0xFF8A5A2A.toInt()
private const val SHADE_GRASS = 0xFF3F6E1E.toInt()
private const val SHADE_GRASS_2 = 0xFF2E5A1C.toInt()
private const val GREEN_CACTUS_D = 0xFF2F6E2F.toInt()
private const val GREEN_CACTUS_M = 0xFF4E9A3F.toInt()
private const val GREEN_CACTUS_L = 0xFF82C46A.toInt()
private const val DUNE_SHADOW = 0xFFC09458.toInt()
private const val WOOD_LIGHT = 0xFFB87C48.toInt()
private const val PARCH = 0xFFF0DCA8.toInt()

/** Pasangan empat nilai (tuple Python 4-elemen) untuk daftar segmen. */
private data class Q4(val a: Int, val b: Int, val c: Int, val d: Int)

/** Pembulatan half-up, sama dengan Python round_half_up (floor(x + 0.5)). */
private fun roundHalfUp(x: Double): Int = Math.floor(x + 0.5).toInt()

/** LCG 32-bit deterministik; identik dengan Lcg di world_final.py. */
private class WorldLcg(seed: Long) {
    private var state: Long = seed and 0xFFFFFFFFL

    private fun next(): Long {
        state = (state * 1664525L + 1013904223L) and 0xFFFFFFFFL
        return state
    }

    fun nextInt(n: Int): Int = Math.floorMod((next() ushr 16).toInt(), n)
    fun randint(a: Int, b: Int): Int = a + nextInt(b - a + 1)
    fun chance(pct: Int): Boolean = nextInt(100) < pct
}

/** Seed = variant * 7919 + k * 104729 + 17, dihitung dalam Long agar tidak overflow. */
private fun rnd(variant: Int, k: Int): WorldLcg =
    WorldLcg(variant.toLong() * 7919L + k.toLong() * 104729L + 17L)

internal object PixelWorldAndItems {

    fun drawTile(type: TileType, variant: Int): ImageBitmap {
        val g = PixelGrid(32, 32)
        val f = ((variant % 6) + 6) % 6
        when (type) {
            TileType.GRASS -> drawGrass(g, variant)
            TileType.GRASS_FLOWER -> {
                g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
                g.ellipse(16, 16, 10, 8, ColorHex.GRASS_LIGHT)
                // White and yellow R2-style wildflowers
                g.rect(6, 7, 3, 3, WHITE); g.px(7, 8, GOLD_LIGHT)
                g.rect(21, 18, 3, 3, GOLD_LIGHT); g.px(22, 19, FIRE_MID)
                g.rect(11, 24, 3, 2, WHITE); g.px(12, 24, BLUE_LIGHT)
                g.px(7, 10, ColorHex.GRASS_DARK); g.px(22, 21, ColorHex.GRASS_DARK)
            }
            TileType.FOREST_FLOOR -> {
                g.rect(0, 0, 32, 32, ColorHex.FOREST_BASE)
                g.ellipse(10 + (f % 3) * 3, 12, 6, 4, ColorHex.FOREST_MID)
                g.ellipse(22, 23, 5, 4, ColorHex.FOREST_SHADOW)
                // Small fern blades & twigs
                g.rect(6, 22, 4, 2, GREEN_MID); g.rect(7, 20, 2, 2, GREEN_LIGHT)
                g.rect(19, 8, 5, 2, EARTH_DARK); g.px(25, 18, GOLD_MID)
            }
            TileType.BEACH_SAND -> {
                g.rect(0, 0, 32, 32, ColorHex.SAND_LIGHT)
                g.ellipse(12 + (f % 2) * 4, 14, 7, 4, ColorHex.SAND_MID)
                g.rect(5, 24, 4, 2, ColorHex.SAND_DARK)
                g.rect(22, 7, 4, 2, CREAM)
                // Tiny seashell
                g.rect(20, 22, 3, 2, WHITE); g.px(21, 21, FIRE_LIGHT)
            }
            TileType.DIRT_PATH -> drawDirt(g, variant)
            TileType.STONE_PATH -> {
                g.rect(0, 0, 32, 32, STEEL_DARK)
                g.rect(1, 1, 14, 14, STEEL_MID); g.rect(17, 1, 14, 14, STEEL_MID)
                g.rect(1, 17, 14, 14, STEEL_MID); g.rect(17, 17, 14, 14, STEEL_MID)
                g.rect(2, 2, 6, 2, STEEL_LIGHT); g.rect(18, 18, 6, 2, STEEL_LIGHT)
                g.rect(18, 3, 4, 2, STEEL_LIGHT); g.rect(3, 19, 5, 2, STEEL_LIGHT)
            }
            TileType.TREE -> drawTree(g, variant)
            TileType.ROCK -> drawRock(g, variant)
            TileType.WATER -> drawWater(g, variant)
            TileType.SHORELINE_WATER -> drawShoreline(g, variant)
            TileType.WOODEN_DOCK -> {
                // R2-style wooden pier extending over animated water
                g.rect(0, 0, 32, 32, BLUE_MID)
                g.rect((f * 4) % 24, 2, 7, 2, BLUE_LIGHT)
                g.rect(((f * 4) + 14) % 24, 28, 7, 2, BLUE_LIGHT)
                // Wooden pilings & cross-planks
                g.rect(2, 4, 28, 24, EARTH_DARK)
                for (x in 3..27 step 5) {
                    g.rect(x, 5, 4, 22, EARTH_MID)
                    g.rect(x, 6, 3, 18, EARTH_LIGHT)
                }
                g.rect(2, 3, 28, 2, BROWN_DARK); g.rect(2, 27, 28, 2, BROWN_DARK)
                // Corner posts
                g.rect(2, 2, 4, 5, BROWN_MID); g.rect(26, 2, 4, 5, BROWN_MID)
                g.rect(2, 25, 4, 5, BROWN_MID); g.rect(26, 25, 4, 5, BROWN_MID)
            }
            TileType.BRIDGE -> {
                g.rect(0, 0, 32, 32, BLUE_MID)
                g.rect(0, 3, 32, 26, EARTH_MID)
                for (x in 0 until 32 step 6) {
                    g.rect(x, 3, 2, 26, EARTH_DARK)
                    g.rect(x + 2, 4, 3, 24, EARTH_LIGHT)
                }
                g.rect(0, 2, 32, 2, BROWN_DARK); g.rect(0, 28, 32, 2, BROWN_DARK)
            }
            TileType.GRAND_GATE -> drawGrandGate(g, variant)
            TileType.MARKET_STALL -> drawMarketStall(g, variant)
            TileType.INTERIOR_FLOOR -> drawInteriorFloor(g, variant)
            TileType.INTERIOR_WALL -> drawInteriorWall(g, variant)
            TileType.INTERIOR_RUG -> drawInteriorRug(g, variant)
            TileType.TABLE_CHAIR -> drawTableChair(g, variant)
            TileType.BED -> drawBed(g, variant)
            TileType.ANVIL_FORGE -> drawAnvilForge(g, variant)
            TileType.HOUSE_WALL -> drawHouseWall(g, variant)
            TileType.HOUSE_ROOF -> drawHouseRoof(g, variant)
            TileType.HOUSE_DOOR -> drawHouseDoor(g, variant)
            TileType.FENCE -> {
                g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
                g.rect(3, 8, 5, 20, EARTH_MID); g.rect(24, 8, 5, 20, EARTH_MID)
                g.rect(0, 12, 32, 4, EARTH_LIGHT); g.rect(0, 20, 32, 4, EARTH_DARK)
            }
            TileType.SIGNPOST -> {
                g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
                g.rect(14, 16, 4, 14, EARTH_DARK)
                g.rect(5, 6, 22, 12, EARTH_MID)
                g.rect(7, 8, 18, 2, CREAM); g.rect(7, 12, 14, 2, CREAM)
            }
            TileType.CITY_PLAZA -> {
                g.rect(0, 0, 32, 32, BROWN_LIGHT)
                g.rect(0, 0, 16, 16, CREAM); g.rect(16, 16, 16, 16, CREAM)
                g.rect(1, 1, 14, 14, EARTH_LIGHT)
            }
            TileType.CITY_BRICK -> drawCityBrick(g, variant)
            TileType.MAGIC_PILLAR -> drawMagicPillar(g, variant)
            TileType.BOOKSHELF -> drawBookshelf(g, variant)
            TileType.SHOP_COUNTER -> drawShopCounter(g, variant)
            TileType.GUILD_EMBLEM -> drawGuildEmblem(g, variant)
            TileType.DUNGEON_FLOOR -> drawDungeonFloor(g, variant)
            TileType.DUNGEON_WALL -> drawDungeonWall(g, variant)
            TileType.TORCH -> drawTorch(g, variant)
            TileType.STAIRS -> drawStairs(g, variant)
            TileType.CHEST_CLOSED -> drawChest(g, false)
            TileType.CHEST_OPEN -> drawChest(g, true)
            TileType.SPIKE_TRAP -> drawSpikeTrap(g, variant)
            TileType.PORTAL -> drawPortal(g, variant)
            TileType.SAND -> {
                g.rect(0, 0, 32, 32, EARTH_LIGHT)
                g.rect(6, 10, 5, 2, EARTH_MID)
                g.rect(20, 22, 6, 2, GOLD_LIGHT)
            }
            TileType.DUNE -> drawDune(g, variant)
            TileType.CACTUS -> drawCactus(g, variant)
            TileType.OASIS -> drawOasis(g, variant)
            TileType.DESERT_TENT -> drawDesertTent(g, variant)
            TileType.BONES -> {
                g.rect(0, 0, 32, 32, EARTH_MID)
                g.rect(8, 12, 16, 3, CREAM)
                g.ellipse(18, 18, 5, 4, WHITE)
            }
            TileType.DEMON_GROUND -> {
                g.rect(0, 0, 32, 32, DARK_SHADOW)
                g.rect(5, 7, 5, 2, DARK_MID)
                g.rect(19, 21, 6, 2, CRIMSON_DARK)
            }
            TileType.OBSIDIAN_WALL -> {
                g.rect(0, 0, 32, 32, OUTLINE)
                g.rect(2, 2, 28, 28, DARK_SHADOW)
                g.rect(4, 4, 10, 10, DARK_MID)
                g.rect(18, 18, 10, 10, DARK_LIGHT)
            }
            TileType.FIRE_CRACK -> {
                g.rect(0, 0, 32, 32, DARK_SHADOW)
                g.line(4, 6, 16, 16, FIRE_DARK)
                g.line(16, 16, 27, 25, FIRE_MID)
                g.rect(14, 14, 4, 4, FIRE_LIGHT)
            }
            TileType.DEMON_ALTAR -> {
                g.rect(0, 0, 32, 32, DARK_SHADOW)
                g.rect(6, 6, 20, 20, DARK_MID)
                g.ellipse(16, 14, 6, 6, CRIMSON_LIGHT)
            }
            TileType.FORTRESS_FLOOR -> {
                g.rect(0, 0, 32, 32, BROWN_DARK)
                g.rect(1, 1, 14, 14, BROWN_MID); g.rect(17, 17, 14, 14, BROWN_MID)
            }
            TileType.FORTRESS_WALL -> {
                g.rect(0, 0, 32, 32, STEEL_DARK)
                g.rect(2, 2, 28, 12, BROWN_MID)
                g.rect(2, 18, 28, 12, BROWN_DARK)
                g.rect(2, 2, 28, 3, GOLD_MID)
            }
            TileType.IRON_GATE -> {
                g.rect(0, 0, 32, 32, BROWN_DARK)
                for (x in 4..26 step 6) {
                    g.rect(x, 0, 3, 32, STEEL_MID)
                }
                g.rect(0, 14, 32, 3, STEEL_LIGHT)
            }
            TileType.BANNER -> {
                g.rect(0, 0, 32, 32, BROWN_DARK)
                g.rect(9, 2, 14, 24, CRIMSON_MID)
                g.rect(11, 4, 10, 14, CRIMSON_LIGHT)
                g.rect(14, 8, 4, 10, GOLD_LIGHT)
            }
            TileType.CANNON -> {
                g.rect(0, 0, 32, 32, BROWN_DARK)
                g.rect(6, 10, 20, 12, STEEL_DARK)
                g.rect(8, 12, 16, 6, STEEL_MID)
                g.ellipse(10, 22, 4, 4, BROWN_LIGHT)
            }
        }
        return g.toImageBitmap()
    }

    // ==================================================================================
    // Kompilasi 3 — port dari preview FINAL (world_final.py). Semua branch yang dipindahkan
    // menggambar ke PixelGrid(32, 32) yang sama dengan drawTile. Primitif: rect, px,
    // shadedRect, triangle. Tanpa ellipse / drawCircle / gradient.
    // ==================================================================================

    private fun blob(g: PixelGrid, cx: Int, cy: Int, r: Int, c: Int) {
        for (dy in -r..r) {
            val hw = roundHalfUp(Math.sqrt(maxOf(0, r * r - dy * dy).toDouble()))
            g.rect(cx - hw, cy + dy, 2 * hw + 1, 1, c)
        }
    }

    private fun bladeStroke(g: PixelGrid, x: Int, y: Int, length: Int, c: Int) {
        for (i in 0 until length) g.px(x + i, y - i, c)
    }

    private fun grassTuft(g: PixelGrid, x: Int, y: Int, light: Int, dark: Int) {
        g.rect(x - 1, y, 4, 1, dark)
        bladeStroke(g, x - 1, y - 1, 3, dark)
        bladeStroke(g, x, y - 1, 3, light)
        g.px(x + 2, y - 3, light)
        g.px(x + 2, y - 2, light)
    }

    private fun pebble(g: PixelGrid, x: Int, y: Int, w: Int, h: Int) {
        g.rect(x - 1, y - 1, w + 2, h + 2, ColorHex.FOREST_SHADOW)
        g.shadedRect(x, y, w, h, STEEL_LIGHT, STEEL_MID, STEEL_DARK)
    }

    private fun stoneBlock(
        g: PixelGrid, x: Int, y: Int, w: Int, h: Int,
        mid: Int = STEEL_MID, light: Int = STEEL_LIGHT, dark: Int = STEEL_DARK, outline: Int = OUTLINE
    ) {
        g.rect(x, y, w, h, outline)
        g.shadedRect(x + 1, y + 1, w - 2, h - 2, light, mid, dark)
        g.px(x + 1, y + 1, outline)
        g.px(x + w - 2, y + h - 2, outline)
    }

    private fun pebbleCluster(g: PixelGrid, rng: WorldLcg, x0: Int, y0: Int, n: Int) {
        repeat(n) {
            val x = x0 + rng.randint(-3, 3)
            val y = y0 + rng.randint(-2, 2)
            val w = rng.randint(2, 3)
            val h = rng.randint(2, 3)
            pebble(g, x, y, w, h)
            g.px(x + w - 1, y + h, EARTH_DARK)
        }
    }

    // ---------- Tanah & alam ----------
    private fun drawGrass(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 1)
        g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
        repeat(4) {
            val x = rng.randint(0, 26)
            val y = rng.randint(0, 28)
            val w = rng.randint(4, 8)
            g.rect(x + 1, y, w - 2, 1, ColorHex.GRASS_DARK)
            g.rect(x, y + 1, w, 1, ColorHex.GRASS_DARK)
        }
        repeat(3) {
            val x = rng.randint(0, 27)
            val y = rng.randint(0, 29)
            val w = rng.randint(3, 6)
            g.rect(x, y, w, 1, ColorHex.GRASS_LIGHT)
        }
        repeat(rng.randint(5, 7)) {
            val x = rng.randint(1, 29)
            val y = rng.randint(4, 30)
            val light = if (rng.chance(60)) ColorHex.GRASS_LIGHT else ColorHex.GRASS_HILIGHT
            grassTuft(g, x, y, light, ColorHex.GRASS_DARK)
        }
        when (Math.floorMod(variant, 4)) {
            0 -> {
                for ((x, y) in listOf(10 to 27, 25 to 15)) {
                    grassTuft(g, x, y, ColorHex.GRASS_HILIGHT, ColorHex.GRASS_DARK)
                }
            }
            1 -> {
                for (p in listOf(Q4(5, 8, 5, 3), Q4(11, 11, 3, 2), Q4(20, 21, 5, 4))) {
                    // p = (x, y, w, h)
                    g.rect(p.a, p.b + p.d, p.c + 1, 1, SHADE_GRASS)
                    pebble(g, p.a, p.b, p.c, p.d)
                }
                grassTuft(g, 23, 12, ColorHex.GRASS_HILIGHT, ColorHex.GRASS_DARK)
            }
            2 -> {
                for ((x, y) in listOf(7 to 12, 19 to 8, 13 to 24, 26 to 27)) {
                    g.px(x, y, WHITE); g.px(x + 1, y, WHITE); g.px(x, y - 1, WHITE); g.px(x + 1, y + 1, WHITE)
                    g.px(x, y, GOLD_LIGHT)
                    g.rect(x, y + 1, 1, 3, ColorHex.GRASS_DARK)
                    g.px(x - 1, y + 2, ColorHex.GRASS_LIGHT)
                    g.px(x + 1, y + 2, ColorHex.GRASS_LIGHT)
                }
            }
            else -> {
                for (y0 in listOf(7, 19, 28)) {
                    var x = rng.randint(-4, 0)
                    while (x < 32) {
                        bladeStroke(g, x, y0, rng.randint(3, 5), ColorHex.GRASS_HILIGHT)
                        x += rng.randint(7, 10)
                    }
                }
            }
        }
    }

    private fun drawDirt(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 2)
        val v3 = Math.floorMod(variant, 3)
        g.rect(0, 0, 32, 32, EARTH_MID)
        for (y in 3 until 31 step 5) {
            var x = rng.randint(-6, 0)
            while (x < 32) {
                val ln = rng.randint(2, 4)
                g.rect(x, y, ln, 1, EARTH_LIGHT)
                g.rect(x + 1, y + 1, maxOf(1, ln - 1), 1, EARTH_DARK)
                x += rng.randint(6, 12)
            }
        }
        if (v3 == 0) {
            for ((x, y) in listOf(6 to 9, 7 to 10, 8 to 10, 9 to 11, 10 to 11, 11 to 12, 11 to 13)) {
                g.px(x, y, BROWN_DARK)
            }
            g.px(10, 14, BROWN_DARK)
        }
        if (v3 == 1) {
            pebbleCluster(g, rng, 7, 6, 3)
        } else {
            pebbleCluster(g, rng, 22, 20, 2)
        }
        if (v3 == 2) {
            for (x in 0 until 32) {
                val h = rng.randint(1, 3)
                for (i in 0 until h) {
                    g.px(x, i, if (i != 0) ColorHex.GRASS_DARK else ColorHex.GRASS_BASE)
                }
                if (rng.chance(50)) g.px(x, 31 - h + 1, ColorHex.GRASS_BASE)
            }
        }
    }

    private fun drawWater(g: PixelGrid, variant: Int) {
        val f = Math.floorMod(variant, 6)
        val rng = rnd(variant, 3)
        g.rect(0, 0, 32, 32, BLUE_MID)
        var x = rng.randint(1, 4)
        while (x < 28) {
            val ln = rng.randint(3, 6)
            g.rect(x, rng.randint(0, 1), ln, 1, BLUE_LIGHT)
            x += ln + rng.randint(3, 7)
        }
        x = rng.randint(2, 6)
        while (x < 28) {
            val ln = rng.randint(3, 6)
            g.rect(x, rng.randint(30, 31), ln, 1, BLUE_LIGHT)
            x += ln + rng.randint(4, 8)
        }
        for ((y, x0, x1) in listOf(Triple(14, 9, 15), Triple(16, 17, 25), Triple(20, 6, 12))) {
            g.rect(x0, y, x1 - x0, 1, BLUE_DARK)
        }
        val shift = intArrayOf(0, 1, 2, 2, 1, 0)[f]
        val segs = listOf(Triple(6, 3, 5), Triple(11, 15, 4), Triple(22, 5, 6), Triple(26, 20, 3))
        for ((y, x0, ln) in segs) {
            val sx = 2 + (x0 + shift * 2) % 22
            g.rect(sx, y, ln, 1, BLUE_LIGHT)
            g.rect(sx + 1, y - 1, maxOf(1, ln - 2), 1, WATER_HIGHLIGHT)
            g.px(sx + ln - 1, y + 1, BLUE_DARK)
        }
        g.px((7 + f * 4) % 26 + 3, 18, WATER_HIGHLIGHT)
    }

    private fun drawShoreline(g: PixelGrid, variant: Int) {
        val f = Math.floorMod(variant, 6)
        val t = intArrayOf(0, 1, 2, 2, 1, 0)[f]
        val rng = rnd(variant, 4)
        g.rect(0, 0, 32, 32, BLUE_MID)
        g.rect(0, 0, 32, 5 + t, ColorHex.SAND_LIGHT)
        for (y in 1 until 5 + t step 2) {
            var x = rng.randint(-8, 0)
            while (x < 32) {
                g.rect(x, y, rng.randint(3, 5), 1, ColorHex.SAND_MID)
                x += rng.randint(9, 13)
            }
        }
        for (x in 0 until 32) {
            if (rng.chance(40)) g.px(x, 5 + t, ColorHex.SAND_DARK)
        }
        val foam1 = listOf(Pair((f * 2) % 18 + 1, 5), Pair((12 + f * 2) % 20 + 2, 4), Pair((22 + f * 3) % 20 + 2, 4))
        for ((x, w) in foam1) {
            g.rect(x, 7 + t, w, 1, WHITE)
            g.rect(x + 1, 8 + t, w - 2, 1, BLUE_LIGHT)
        }
        val foam2 = listOf(Pair((4 + f * 3) % 20 + 2, 4), Pair((18 + f * 2) % 18 + 2, 3))
        for ((x, w) in foam2) {
            g.rect(x, 9 + t, w, 1, WATER_HIGHLIGHT)
        }
        val foam3 = listOf(Triple((6 + f * 4) % 20 + 2, 15, 4), Triple((16 + f * 2) % 18 + 2, 21, 5), Triple((2 + f * 5) % 20 + 2, 27, 4))
        for ((x, y, w) in foam3) {
            g.rect(x, y, w, 1, WHITE)
            g.rect(x + 1, y + 1, w - 2, 1, BLUE_LIGHT)
        }
        for ((y, x0, x1) in listOf(Triple(18, 9, 14), Triple(19, 17, 23))) {
            g.rect(x0, y, x1 - x0, 1, BLUE_DARK)
        }
    }

    // ---------- Objek ----------
    private fun drawTree(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 5)
        g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
        // ambient occlusion: (y, x0, x1, warna)
        for (p in listOf(Q4(26, 8, 28, SHADE_GRASS), Q4(27, 9, 30, SHADE_GRASS), Q4(28, 11, 31, SHADE_GRASS_2),
            Q4(29, 14, 31, SHADE_GRASS_2), Q4(30, 20, 31, SHADE_GRASS))) {
            g.rect(p.b, p.a, p.c - p.b, 1, p.d)
        }
        g.rect(13, 20, 6, 10, BROWN_DARK)
        g.rect(14, 20, 4, 9, BROWN_MID)
        g.rect(15, 21, 1, 8, BROWN_LIGHT)
        g.rect(17, 22, 1, 6, BROWN_DARK)
        g.rect(11, 27, 2, 2, BROWN_DARK)
        g.rect(19, 27, 2, 2, BROWN_DARK)
        blob(g, 16, 13, 12, ColorHex.FOREST_SHADOW)
        blob(g, 16, 12, 11, ColorHex.FOREST_BASE)
        blob(g, 15, 11, 8, ColorHex.FOREST_MID)
        blob(g, 14, 9, 4, ColorHex.GRASS_BASE)
        g.rect(9, 8, 4, 1, ColorHex.GRASS_HILIGHT)
        g.rect(10, 6, 3, 1, ColorHex.GRASS_HILIGHT)
        g.rect(4, 12, 3, 2, ColorHex.FOREST_BASE)
        g.rect(3, 13, 2, 2, ColorHex.FOREST_SHADOW)
        g.rect(25, 8, 3, 2, ColorHex.FOREST_MID)
        g.rect(27, 9, 2, 2, ColorHex.FOREST_SHADOW)
        repeat(3) {
            val x = rng.randint(8, 22)
            val y = rng.randint(5, 17)
            g.rect(x, y, 2, 1, ColorHex.FOREST_SHADOW)
        }
        if (Math.floorMod(variant, 2) == 1) g.rect(9, 14, 2, 2, ColorHex.GRASS_LIGHT)
    }

    private fun drawRock(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
        for (p in listOf(Q4(25, 5, 28, SHADE_GRASS), Q4(26, 7, 30, SHADE_GRASS_2), Q4(27, 10, 29, SHADE_GRASS_2))) {
            g.rect(p.b, p.a, p.c - p.b, 1, p.d)
        }
        stoneBlock(g, 4, 12, 15, 12)
        g.rect(6, 13, 4, 1, STEEL_LIGHT)
        g.rect(8, 17, 3, 1, STEEL_DARK)
        g.px(12, 20, STEEL_DARK)
        stoneBlock(g, 17, 18, 11, 9, mid = EARTH_MID, light = EARTH_LIGHT, dark = EARTH_DARK)
        g.rect(19, 20, 3, 1, EARTH_LIGHT)
        g.rect(5, 23, 2, 1, ColorHex.GRASS_DARK)
        g.rect(21, 26, 3, 1, ColorHex.GRASS_DARK)
        if (Math.floorMod(variant, 2) == 1) g.rect(12, 8, 2, 2, ColorHex.GRASS_HILIGHT)
    }

    private fun drawDune(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 12)
        g.rect(0, 0, 32, 32, EARTH_LIGHT)
        val bands = listOf(
            Triple(5, ColorHex.SAND_LIGHT, 2), Triple(9, ColorHex.SAND_LIGHT, 2), Triple(13, ColorHex.SAND_MID, 3),
            Triple(18, DUNE_SHADOW, 3), Triple(22, EARTH_MID, 2)
        )
        for ((y0, c, h) in bands) {
            val y = y0 + rng.randint(-1, 1)
            val x0 = rng.randint(2, 7)
            val x1 = 32 - rng.randint(2, 7)
            g.rect(x0, y, x1 - x0, h, c)
            if (rng.chance(50)) {
                g.rect(x0 + rng.randint(4, 8), y + h, rng.randint(3, 6), 1, c)
            }
        }
        for (y in listOf(4, 12, 24)) {
            var x = rng.randint(3, 8)
            while (x < 26) {
                g.rect(x, y, rng.randint(3, 5), 1, ColorHex.SAND_MID)
                x += rng.randint(8, 12)
            }
        }
        g.rect(rng.randint(3, 8), 27, rng.randint(10, 14), 2, DUNE_SHADOW)
        g.rect(rng.randint(14, 18), 29, rng.randint(8, 12), 1, EARTH_MID)
    }

    private fun drawCactus(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, EARTH_LIGHT)
        g.rect(9, 27, 16, 2, DUNE_SHADOW)
        g.rect(12, 5, 8, 23, GREEN_CACTUS_D)
        g.rect(13, 5, 5, 22, GREEN_CACTUS_M)
        g.rect(13, 6, 1, 20, GREEN_CACTUS_L)
        g.rect(14, 5, 2, 1, GREEN_CACTUS_L)
        g.rect(6, 12, 6, 4, GREEN_CACTUS_D)
        g.rect(6, 12, 5, 3, GREEN_CACTUS_M)
        g.rect(6, 8, 4, 5, GREEN_CACTUS_D)
        g.rect(6, 8, 3, 4, GREEN_CACTUS_M)
        g.rect(18, 15, 7, 4, GREEN_CACTUS_D)
        g.rect(19, 15, 5, 3, GREEN_CACTUS_M)
        g.rect(21, 10, 4, 6, GREEN_CACTUS_D)
        g.rect(21, 10, 3, 5, GREEN_CACTUS_M)
        for ((x, y) in listOf(15 to 9, 18 to 12, 8 to 14, 24 to 13, 15 to 20, 21 to 18)) {
            g.px(x, y, WHITE)
        }
    }

    private fun drawOasis(g: PixelGrid, variant: Int) {
        val f = Math.floorMod(variant, 6)
        val rng = rnd(variant, 13)
        g.rect(0, 0, 32, 32, ColorHex.SAND_LIGHT)
        g.rect(2, 3, 28, 26, ColorHex.SAND_MID)
        val ox = rng.randint(-2, 2)
        val oy = rng.randint(-1, 1)
        val rows = listOf(
            Triple(8 + oy, 11 + ox, 21 + ox), Triple(10 + oy, 7 + ox, 25 + ox), Triple(12 + oy, 5 + ox, 27 + ox),
            Triple(14 + oy, 5 + ox, 27 + ox), Triple(16 + oy, 7 + ox, 25 + ox), Triple(18 + oy, 9 + ox, 23 + ox),
            Triple(20 + oy, 12 + ox, 20 + ox)
        )
        for ((y, x0, x1) in rows) g.rect(x0, y, x1 - x0, 2, BLUE_MID)
        for ((y, x0, x1) in rows.subList(1, rows.size - 1)) {
            g.rect(x0 + 2, y + 1, maxOf(1, x1 - x0 - 4), 1, BLUE_DARK)
        }
        val sx = (f * 2) % 8
        g.rect(8 + sx, 11, 5, 1, BLUE_LIGHT)
        g.rect(16 + sx % 4, 15, 4, 1, BLUE_LIGHT)
        g.px(9 + sx, 10, WHITE)
        val palmX = rng.randint(22, 25)
        g.rect(palmX, 6, 2, 9, BROWN_DARK)
        g.triangle(palmX - 4, 6, palmX + 2, 2, palmX - 2, 7, ColorHex.GRASS_DARK)
        g.triangle(palmX + 2, 6, palmX + 7, 4, palmX + 2, 8, ColorHex.GRASS_BASE)
        g.triangle(palmX - 3, 5, palmX + 2, 6, palmX - 5, 8, ColorHex.GRASS_HILIGHT)
    }

    private fun drawDesertTent(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, EARTH_LIGHT)
        g.rect(4, 27, 26, 2, DUNE_SHADOW)
        g.triangle(3, 27, 16, 5, 16, 27, CREAM)
        g.triangle(16, 5, 29, 27, 16, 27, DUNE_SHADOW)
        g.triangle(4, 27, 16, 6, 14, 27, PARCH)
        g.rect(15, 5, 1, 22, BROWN_DARK)
        g.triangle(10, 27, 16, 16, 22, 27, BROWN_DARK)
        g.triangle(12, 27, 16, 18, 20, 27, EARTH_DARK)
        g.rect(16, 3, 4, 2, CRIMSON_MID)
        g.px(16, 3, CRIMSON_LIGHT)
        if (Math.floorMod(variant, 2) == 1) g.rect(26, 22, 3, 3, GOLD_MID)
    }

    // ---------- Kota & bangunan ----------
    private fun drawHouseRoof(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 6)
        g.rect(0, 0, 32, 32, CRIMSON_DARK)
        for ((r, y) in (2 until 32 step 4).withIndex()) {
            val off = Math.floorMod(r + variant, 2) * 4
            for (x in -off until 32 step 8) {
                val x0 = maxOf(0, x)
                val tone = if (rng.chance(75)) CRIMSON_MID else CRIMSON_LIGHT
                g.rect(x0, y, 8, 3, tone)
                g.rect(x0 + 1, y, 6, 1, CRIMSON_LIGHT)
                g.px(x0, y + 2, CRIMSON_DARK)
                g.rect(x0 + 7, y, 1, 3, BROWN_DARK)
                g.rect(x0 + 1, y + 2, 6, 1, CRIMSON_DARK)
            }
        }
        g.rect(0, 0, 32, 2, BROWN_DARK)
        g.rect(0, 0, 32, 1, CRIMSON_LIGHT)
        if (Math.floorMod(variant, 2) == 1) {
            g.px(5, 11, ColorHex.GRASS_DARK)
            g.px(6, 11, ColorHex.GRASS_DARK)
            g.px(24, 23, ColorHex.GRASS_DARK)
        }
    }

    private fun drawHouseWall(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 7)
        g.rect(0, 0, 32, 32, CREAM)
        if (Math.floorMod(variant, 2) == 0) {
            for ((r, y) in (0 until 28 step 6).withIndex()) {
                g.rect(0, y + 5, 32, 1, EARTH_LIGHT)
                val off = Math.floorMod(r + variant, 2) * 5
                for (x in off - 10 until 32 step 10) {
                    g.rect(maxOf(0, x), y, 1, 5, EARTH_LIGHT)
                    g.rect(maxOf(0, x) + 1, y + 1, 2, 1, WHITE)
                }
            }
        } else {
            for (y in 3 until 28 step 7) {
                g.rect(0, y, 32, 1, EARTH_LIGHT)
                var x = rng.randint(0, 6)
                while (x < 32) {
                    g.rect(x, y + 3, rng.randint(3, 5), 1, WHITE)
                    x += rng.randint(8, 12)
                }
            }
            for ((x, y) in listOf(20 to 18, 21 to 19, 21 to 20, 22 to 21)) g.px(x, y, EARTH_DARK)
        }
        g.rect(0, 28, 32, 4, BROWN_MID)
        g.rect(0, 28, 32, 1, BROWN_LIGHT)
        g.rect(0, 31, 32, 1, BROWN_DARK)
        g.rect(7, 7, 18, 14, BROWN_DARK)
        g.rect(8, 8, 16, 12, BROWN_MID)
        g.rect(9, 9, 14, 10, BLUE_LIGHT)
        g.rect(15, 9, 2, 10, BROWN_DARK)
        g.rect(9, 13, 14, 2, BROWN_DARK)
        g.rect(10, 10, 3, 1, WHITE)
        g.px(11, 11, WHITE)
        g.px(12, 12, WHITE)
        g.rect(7, 21, 18, 2, STEEL_DARK)
        g.rect(7, 21, 18, 1, BROWN_MID)
    }

    private fun drawHouseDoor(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, CREAM)
        g.rect(4, 1, 24, 31, STEEL_DARK)
        g.rect(5, 2, 22, 29, STEEL_MID)
        g.rect(5, 2, 22, 1, STEEL_LIGHT)
        g.rect(5, 2, 1, 29, STEEL_LIGHT)
        g.rect(8, 6, 16, 26, BROWN_DARK)
        g.rect(9, 7, 14, 24, EARTH_DARK)
        for (x in listOf(11, 15, 19)) g.rect(x, 8, 1, 22, BROWN_MID)
        if (Math.floorMod(variant, 2) == 0) {
            g.rect(10, 12, 4, 8, BROWN_MID)
            g.rect(16, 12, 4, 8, BROWN_MID)
            g.px(10, 12, EARTH_LIGHT)
            g.px(16, 12, EARTH_LIGHT)
        } else {
            g.rect(10, 10, 4, 4, BROWN_MID)
            g.rect(16, 10, 4, 4, BROWN_MID)
            g.rect(10, 16, 4, 4, BROWN_MID)
            g.rect(16, 16, 4, 4, BROWN_MID)
        }
        g.px(9, 9, STEEL_LIGHT)
        g.px(9, 22, STEEL_LIGHT)
        g.rect(19, 19, 2, 2, GOLD_LIGHT)
        g.px(19, 19, GOLD_MID)
        g.px(12, 26, STEEL_LIGHT)
        g.px(20, 26, STEEL_LIGHT)
        g.rect(8, 30, 16, 1, BROWN_DARK)
    }

    private fun drawCityBrick(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 11)
        g.rect(0, 0, 32, 32, BROWN_MID)
        for ((r, y) in (0 until 32 step 8).withIndex()) {
            val off = Math.floorMod(r + variant, 2) * 8
            for (x in off - 16 until 32 step 16) {
                val c = if (rng.chance(70)) BROWN_LIGHT else BROWN_DARK
                g.rect(maxOf(0, x) + 1, y + 1, 14, 6, c)
                g.rect(maxOf(0, x) + 1, y + 1, 14, 1, EARTH_LIGHT)
                g.rect(maxOf(0, x) + 1, y + 6, 14, 1, BROWN_DARK)
            }
        }
    }

    private fun drawGrandGate(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, STEEL_MID)
        stoneBlock(g, 0, 0, 8, 32, mid = BROWN_MID, light = BROWN_LIGHT, dark = BROWN_DARK)
        stoneBlock(g, 24, 0, 8, 32, mid = BROWN_MID, light = BROWN_LIGHT, dark = BROWN_DARK)
        g.rect(8, 0, 16, 5, GOLD_DARK)
        g.rect(8, 0, 16, 2, GOLD_MID)
        g.rect(14, 0, 4, 4, CRIMSON_LIGHT)
        g.rect(9, 6, 14, 26, OUTLINE)
        for ((y, x0, x1) in listOf(Triple(6, 12, 20), Triple(7, 11, 21), Triple(8, 10, 22), Triple(9, 9, 23), Triple(10, 9, 23))) {
            g.rect(x0, y, x1 - x0, 1, OUTLINE)
        }
        g.rect(10, 11, 12, 21, DARK_MID)
        g.rect(10, 11, 12, 2, STEEL_DARK)
        g.rect(8, 6, 1, 26, STEEL_LIGHT)
    }

    private fun drawMarketStall(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, BROWN_LIGHT)
        for (x in 2 until 30 step 6) {
            val c = if ((x / 6) % 2 == 0) CRIMSON_LIGHT else CREAM
            g.rect(x, 2, 6, 11, c)
            g.triangle(x, 13, x + 6, 13, x + 3, 16, c)
        }
        g.rect(2, 1, 28, 1, CRIMSON_DARK)
        g.rect(2, 12, 28, 1, CRIMSON_DARK)
        g.rect(2, 19, 28, 11, EARTH_DARK)
        g.rect(3, 20, 26, 4, EARTH_MID)
        g.rect(3, 20, 26, 1, EARTH_LIGHT)
        g.rect(6, 19, 1, 11, BROWN_DARK)
        g.rect(25, 19, 1, 11, BROWN_DARK)
        g.rect(7, 25, 4, 3, FIRE_MID)
        g.px(8, 25, FIRE_LIGHT)
        g.rect(19, 25, 5, 3, GOLD_MID)
        g.px(20, 25, GOLD_LIGHT)
        if (Math.floorMod(variant, 2) == 1) g.rect(13, 25, 4, 3, ColorHex.GRASS_DARK)
    }

    private fun drawBookshelf(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 10)
        g.rect(0, 0, 32, 32, BROWN_DARK)
        g.rect(2, 2, 28, 28, EARTH_DARK)
        for (y in listOf(2, 16)) {
            g.rect(2, y + 13, 28, 2, BROWN_MID)
            var x = 3
            while (x < 29) {
                val w = rng.randint(2, 3)
                val books = listOf(CRIMSON_MID, BLUE_MID, ColorHex.GRASS_DARK, GOLD_MID, DARK_LIGHT, FIRE_MID)
                val c = books[rng.randint(0, 5)]
                g.rect(x, y + 2, w, 10, c)
                g.rect(x, y + 2, 1, 10, if (c != EARTH_LIGHT) EARTH_LIGHT else CREAM)
                x += w + (if (rng.chance(70)) 1 else 2)
            }
        }
    }

    private fun drawShopCounter(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, EARTH_MID)
        g.rect(0, 6, 32, 20, BROWN_DARK)
        g.rect(1, 7, 30, 18, EARTH_DARK)
        g.rect(1, 7, 30, 2, EARTH_LIGHT)
        for (x in listOf(8, 16, 24)) g.rect(x, 7, 1, 18, BROWN_DARK)
        g.rect(2, 11, 5, 4, BROWN_MID)
        g.rect(10, 11, 5, 4, BROWN_MID)
        g.rect(18, 11, 5, 4, BROWN_MID)
        g.rect(26, 11, 4, 4, BROWN_MID)
        g.rect(4, 3, 4, 4, GOLD_MID)
        g.px(5, 4, GOLD_LIGHT)
        g.rect(14, 4, 5, 3, ColorHex.GRASS_DARK)
        g.px(15, 5, ColorHex.GRASS_LIGHT)
        g.rect(24, 3, 4, 4, CRIMSON_MID)
        g.px(25, 4, CRIMSON_LIGHT)
        if (Math.floorMod(variant, 2) == 1) g.rect(10, 18, 4, 3, FIRE_MID)
    }

    private fun drawGuildEmblem(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, BROWN_MID)
        g.rect(6, 4, 20, 18, GOLD_DARK)
        g.rect(7, 4, 18, 17, GOLD_MID)
        g.rect(8, 4, 16, 1, GOLD_LIGHT)
        g.triangle(7, 21, 25, 21, 16, 28, GOLD_DARK)
        g.triangle(8, 21, 24, 21, 16, 27, GOLD_MID)
        g.rect(10, 7, 12, 12, CRIMSON_DARK)
        g.rect(11, 7, 10, 11, CRIMSON_MID)
        g.rect(15, 7, 2, 11, WHITE)
        g.rect(11, 11, 10, 2, WHITE)
        g.px(11, 7, CRIMSON_LIGHT)
        g.px(20, 17, CRIMSON_DARK)
        if (Math.floorMod(variant, 2) == 1) g.px(16, 2, GOLD_LIGHT)
    }

    private fun drawMagicPillar(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, STEEL_DARK)
        g.rect(8, 3, 16, 26, DARK_MID)
        g.rect(10, 4, 12, 24, STEEL_MID)
        for (x in listOf(12, 16, 20)) {
            g.rect(x, 5, 1, 22, STEEL_DARK)
            g.rect(x + 1, 5, 1, 22, STEEL_LIGHT)
        }
        for ((r, c) in listOf(5 to BLUE_MID, 4 to BLUE_LIGHT, 2 to WHITE)) {
            g.rect(16 - r, 10 - r, 2 * r, 2 * r, c)
        }
        g.px(15, 8, WHITE)
        if (Math.floorMod(variant, 2) == 1) {
            g.px(7, 6, BLUE_LIGHT)
            g.px(25, 20, BLUE_LIGHT)
        }
    }

    private fun drawInteriorFloor(g: PixelGrid, variant: Int) {
        val f = Math.floorMod(variant, 2)
        val rng = rnd(variant, 9)
        g.rect(0, 0, 32, 32, EARTH_DARK)
        for ((r, y) in (0 until 32 step 8).withIndex()) {
            val base = if (Math.floorMod(r + f, 2) == 0) EARTH_MID else BROWN_MID
            g.rect(0, y, 32, 7, base)
            g.rect(0, y, 32, 1, EARTH_LIGHT)
            g.rect(0, y + 6, 32, 1, EARTH_DARK)
            val jx = rng.randint(3, 20)
            g.rect(jx, y, 1, 8, BROWN_DARK)
            g.rect(jx + rng.randint(8, 11), y, 1, 8, BROWN_DARK)
            g.rect(rng.randint(2, 14), y + 3, 5, 1, EARTH_LIGHT)
        }
    }

    private fun drawInteriorWall(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, CREAM)
        g.rect(0, 0, 32, 3, EARTH_DARK)
        g.rect(0, 3, 32, 1, EARTH_LIGHT)
        g.rect(0, 20, 32, 12, BROWN_MID)
        g.rect(0, 20, 32, 1, BROWN_LIGHT)
        for (x in listOf(3, 16, 28)) g.rect(x, 22, 1, 9, BROWN_DARK)
        g.rect(4, 24, 11, 1, EARTH_MID)
        g.rect(17, 24, 10, 1, EARTH_MID)
        if (Math.floorMod(variant, 2) == 0) {
            g.rect(10, 7, 12, 9, BROWN_DARK)
            g.rect(11, 8, 10, 7, BLUE_LIGHT)
            g.rect(15, 8, 2, 7, BROWN_DARK)
            g.rect(11, 11, 10, 1, BROWN_DARK)
            g.px(12, 9, WHITE)
        } else {
            g.rect(9, 9, 14, 2, EARTH_DARK)
            g.rect(9, 11, 14, 1, BROWN_DARK)
            g.rect(12, 6, 3, 3, GOLD_MID)
            g.px(13, 5, GOLD_LIGHT)
        }
    }

    private fun drawInteriorRug(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, CRIMSON_MID)
        g.rect(2, 2, 28, 28, CRIMSON_LIGHT)
        g.rect(4, 4, 24, 24, GOLD_MID)
        g.rect(5, 5, 22, 22, CRIMSON_MID)
        for ((r, c) in listOf(8 to GOLD_LIGHT, 6 to GOLD_MID, 4 to CRIMSON_LIGHT, 2 to GOLD_LIGHT)) {
            for (dy in -r..r) {
                val hw = r - Math.abs(dy)
                g.rect(16 - hw, 16 + dy, 2 * hw + 1, 1, c)
            }
        }
        for (x in 1 until 31 step 3) {
            g.px(x, 0, GOLD_MID)
            g.px(x, 31, GOLD_MID)
        }
    }

    private fun drawTableChair(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, EARTH_MID)
        g.rect(0, 0, 32, 1, EARTH_LIGHT)
        for ((x, y) in listOf(3 to 12, 24 to 12)) {
            g.rect(x, y, 5, 7, BROWN_DARK)
            g.rect(x + 1, y + 1, 3, 5, EARTH_LIGHT)
            g.rect(x + 1, y + 1, 3, 1, CRIMSON_MID)
        }
        g.rect(9, 8, 14, 15, BROWN_DARK)
        g.rect(10, 9, 12, 13, EARTH_LIGHT)
        g.rect(10, 9, 12, 1, WOOD_LIGHT)
        g.rect(10, 20, 12, 2, EARTH_DARK)
        g.rect(14, 9, 4, 13, CRIMSON_MID)
        g.rect(12, 12, 3, 3, CREAM)
        g.rect(17, 13, 3, 3, GOLD_LIGHT)
    }

    private fun drawBed(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, EARTH_MID)
        g.rect(5, 2, 22, 28, BROWN_DARK)
        g.rect(6, 3, 20, 26, BROWN_MID)
        g.rect(6, 3, 20, 1, BROWN_LIGHT)
        g.rect(8, 5, 7, 5, WHITE)
        g.rect(8, 9, 7, 1, CREAM)
        g.rect(17, 5, 7, 5, WHITE)
        g.rect(17, 9, 7, 1, CREAM)
        g.rect(8, 12, 16, 15, CRIMSON_MID)
        g.rect(8, 12, 16, 2, CRIMSON_LIGHT)
        for (y in 16 until 26 step 4) g.rect(9, y, 14, 1, CRIMSON_DARK)
        g.rect(8, 26, 16, 1, CRIMSON_DARK)
        if (Math.floorMod(variant, 2) == 1) g.rect(12, 16, 3, 2, GOLD_MID)
    }

    private fun drawAnvilForge(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, EARTH_DARK)
        g.rect(3, 3, 26, 11, STEEL_DARK)
        g.rect(4, 4, 24, 9, STEEL_MID)
        g.rect(4, 4, 24, 1, STEEL_LIGHT)
        for ((r, c) in listOf(5 to FIRE_DARK, 4 to FIRE_MID, 2 to FIRE_LIGHT, 1 to WHITE)) {
            g.rect(16 - r, 9 - r / 2, 2 * r, r, c)
        }
        g.rect(4, 15, 6, 4, OUTLINE)
        g.rect(12, 15, 4, 3, DARK_MID)
        g.rect(8, 20, 16, 5, STEEL_MID)
        g.rect(8, 20, 16, 1, STEEL_LIGHT)
        g.rect(10, 25, 12, 4, STEEL_DARK)
        g.rect(9, 20, 3, 2, STEEL_LIGHT)
        g.rect(22, 16, 6, 2, BROWN_DARK)
        g.rect(24, 13, 2, 4, STEEL_DARK)
    }

    private fun drawTorch(g: PixelGrid, variant: Int) {
        val f = Math.floorMod(variant, 2)
        g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
        val cx = 16
        val cy = 14
        for ((r, c) in listOf(12 to WARM_DARK, 9 to WARM_MID, 6 to WARM_GLOW, 3 to WARM_HOT)) {
            for (dy in -r..r) {
                val hw = roundHalfUp(Math.sqrt((r * r - dy * dy).toDouble()))
                if (cy + dy >= 0 && cy + dy < 32) g.rect(cx - hw, cy + dy, 2 * hw + 1, 1, c)
            }
        }
        g.rect(14, 16, 4, 12, BROWN_DARK)
        g.rect(15, 16, 2, 12, BROWN_MID)
        g.rect(12, 26, 8, 2, STEEL_DARK)
        g.rect(12, 26, 8, 1, STEEL_MID)
        val flick = if (f == 1) 1 else 0
        g.triangle(16, 3 - flick, 9, 15, 23, 15, FIRE_DARK)
        g.triangle(16, 6 - flick, 11, 15, 21, 15, FIRE_MID)
        g.triangle(16, 9 - flick, 13, 15, 19, 15, FIRE_LIGHT)
        g.rect(15, 13, 2, 2, WHITE)
    }

    private fun drawDungeonFloor(g: PixelGrid, variant: Int) {
        val rng = rnd(variant, 8)
        g.rect(0, 0, 32, 32, DUNGEON_TILE_DARK)
        for ((x, y) in listOf(0 to 0, 16 to 0, 0 to 16, 16 to 16)) {
            stoneBlock(g, x + 1, y + 1, 14, 14, mid = ColorHex.DUNGEON_TILE_MID, light = DUNGEON_TILE_LIGHT,
                dark = DUNGEON_TILE_DARK, outline = ColorHex.DUNGEON_FLOOR_BASE)
        }
        if (Math.floorMod(variant, 2) == 0) {
            for ((x, y) in listOf(20 to 22, 21 to 22, 21 to 23, 22 to 23, 23 to 24)) {
                g.px(x, y, ColorHex.DUNGEON_FLOOR_BASE)
            }
        }
        repeat(2) {
            val x = rng.randint(2, 24)
            val y = rng.randint(2, 24)
            g.rect(x, y, 3, 1, DARK_MID)
            g.rect(x + 1, y + 1, 2, 1, DARK_MID)
        }
        if (Math.floorMod(variant, 2) == 1) g.rect(4, 26, 3, 1, ColorHex.GRASS_DARK)
    }

    private fun drawDungeonWall(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
        for ((r, y) in (0 until 32 step 8).withIndex()) {
            val off = Math.floorMod(r + variant, 2) * 8
            for (x in off - 16 until 32 step 16) {
                stoneBlock(g, maxOf(0, x), y, 15, 7, mid = STEEL_DARK, light = ColorHex.DUNGEON_TILE_MID,
                    dark = ColorHex.DUNGEON_FLOOR_BASE, outline = OUTLINE)
            }
        }
        if (Math.floorMod(variant, 2) == 1) {
            g.rect(2, 9, 3, 1, ColorHex.GRASS_DARK)
            g.px(3, 10, ColorHex.GRASS_DARK)
        }
    }

    private fun drawStairs(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, STEEL_DARK)
        val steps = listOf(3 to STEEL_MID, 8 to STEEL_MID, 13 to ColorHex.DUNGEON_TILE_MID,
            18 to ColorHex.DUNGEON_TILE_MID, 23 to ColorHex.DUNGEON_FLOOR_BASE)
        for ((y, c) in steps) {
            g.rect(4, y, 24, 5, c)
            g.rect(4, y, 24, 1, if (c == STEEL_MID) STEEL_LIGHT else DUNGEON_TILE_LIGHT)
            g.rect(4, y + 4, 24, 1, OUTLINE)
        }
        g.rect(1, 2, 3, 28, ColorHex.DUNGEON_FLOOR_BASE)
        g.rect(28, 2, 3, 28, ColorHex.DUNGEON_FLOOR_BASE)
        g.rect(2, 2, 1, 28, DUNGEON_TILE_LIGHT)
        if (Math.floorMod(variant, 2) == 1) g.rect(12, 26, 4, 1, DARK_MID)
    }

    private fun drawChest(g: PixelGrid, open: Boolean) {
        g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
        if (!open) {
            g.rect(5, 9, 22, 17, BROWN_DARK)
            g.rect(6, 10, 20, 15, BROWN_MID)
            g.rect(6, 10, 20, 1, BROWN_LIGHT)
            g.rect(5, 15, 22, 2, STEEL_DARK)
            g.rect(5, 15, 22, 1, STEEL_MID)
            g.rect(14, 14, 4, 5, GOLD_LIGHT)
            g.rect(15, 15, 2, 3, GOLD_DARK)
            g.rect(6, 22, 3, 2, STEEL_DARK)
            g.rect(23, 22, 3, 2, STEEL_DARK)
        } else {
            g.rect(5, 5, 22, 6, BROWN_DARK)
            g.rect(6, 6, 20, 4, BROWN_MID)
            g.rect(5, 12, 22, 14, BROWN_DARK)
            g.rect(6, 13, 20, 12, OUTLINE)
            g.rect(7, 13, 18, 3, GOLD_MID)
            g.rect(9, 13, 3, 2, GOLD_LIGHT)
            g.rect(19, 13, 4, 2, GOLD_LIGHT)
            g.rect(6, 22, 20, 2, GOLD_DARK)
            g.rect(14, 22, 4, 2, GOLD_LIGHT)
        }
    }

    private fun drawSpikeTrap(g: PixelGrid, variant: Int) {
        g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
        g.rect(3, 8, 26, 18, DUNGEON_TILE_DARK)
        g.rect(4, 9, 24, 16, OUTLINE)
        for (x in listOf(6, 13, 20)) {
            g.triangle(x, 25, x + 5, 25, x + 2, 9, STEEL_MID)
            g.triangle(x + 2, 25, x + 5, 25, x + 3, 10, STEEL_DARK)
            g.px(x + 2, 9, WHITE)
        }
        if (Math.floorMod(variant, 2) == 1) g.rect(24, 4, 3, 1, DARK_MID)
    }

    private fun drawPortal(g: PixelGrid, variant: Int) {
        val f = Math.floorMod(variant, 2)
        g.rect(0, 0, 32, 32, OUTLINE)
        val off = if (f == 1) 1 else 0
        for ((r, c) in listOf(13 to DARK_SHADOW, 11 to DARK_MID, 8 to DARK_LIGHT, 5 to BLUE_LIGHT, 2 to WHITE)) {
            val cx = 16 + (if (r < 8) off else 0)
            val cy = 16
            for (dy in -r..r) {
                val hw = roundHalfUp(Math.sqrt((r * r - dy * dy).toDouble()))
                g.rect(cx - hw, cy + dy, 2 * hw + 1, 1, c)
            }
        }
        val arms = if (f == 0) listOf(16 to 3, 28 to 16, 16 to 29, 3 to 16) else listOf(22 to 6, 26 to 22, 10 to 26, 6 to 10)
        for ((x, y) in arms) {
            g.rect(x - 1, y - 1, 2, 2, BLUE_LIGHT)
            g.px(x, y, WHITE)
        }
    }

    private object ColorHex {
        const val DUNGEON_FLOOR_BASE = 0xFF2B272D.toInt()
        const val DUNGEON_TILE_MID = 0xFF3A353D.toInt()
        const val GRASS_BASE = 0xFF68A832.toInt()
        const val GRASS_LIGHT = 0xFF7EC43B.toInt()
        const val GRASS_HILIGHT = 0xFF93D652.toInt()
        const val GRASS_DARK = 0xFF548A28.toInt()
        const val FOREST_BASE = 0xFF3E7828.toInt()
        const val FOREST_MID = 0xFF529234.toInt()
        const val FOREST_SHADOW = 0xFF2B561B.toInt()
        const val SAND_LIGHT = 0xFFE6C88A.toInt()
        const val SAND_MID = 0xFFD4B06C.toInt()
        const val SAND_DARK = 0xFFB8924C.toInt()
    }

    fun drawVfx(type: String, frame: Int, dir: Direction = Direction.DOWN): ImageBitmap {
        val f = ((frame % 4) + 4) % 4
        return when (type) {
            "slash" -> {
                val g = PixelGrid(48, 48)
                val cx = 24; val cy = 24
                val outerR = 16 + f * 2
                val innerR = 10 + f * 2
                // 4-direction crescent arc band (zero blur, crisp pixels)
                for (yy in 2 until 46) {
                    for (xx in 2 until 46) {
                        val dx = xx - cx
                        val dy = yy - cy
                        val d2 = dx * dx + dy * dy
                        val inBand = d2 in (innerR * innerR)..(outerR * outerR)
                        val inDir = when (dir) {
                            Direction.RIGHT -> dx >= -2 && kotlin.math.abs(dy) <= outerR - 1
                            Direction.LEFT -> dx <= 2 && kotlin.math.abs(dy) <= outerR - 1
                            Direction.DOWN -> dy >= -2 && kotlin.math.abs(dx) <= outerR - 1
                            Direction.UP -> dy <= 2 && kotlin.math.abs(dx) <= outerR - 1
                        }
                        if (inBand && inDir) {
                            val col = when {
                                d2 >= (outerR - 2) * (outerR - 2) -> WHITE
                                d2 >= (innerR + 2) * (innerR + 2) -> GOLD_LIGHT
                                else -> STEEL_LIGHT
                            }
                            g.px(xx, yy, col)
                        }
                    }
                }
                g.addOutline()
                g.toImageBitmap()
            }
            "fire_burst" -> {
                val g = PixelGrid(64, 64)
                val r = 10 + f * 5
                g.ellipse(32, 32, r, r, FIRE_DARK)
                g.ellipse(32, 32, (r - 3).coerceAtLeast(3), (r - 3).coerceAtLeast(3), FIRE_MID)
                g.ellipse(32, 31, (r - 7).coerceAtLeast(2), (r - 7).coerceAtLeast(2), FIRE_LIGHT)
                g.ellipse(32, 30, (r / 3).coerceAtLeast(2), (r / 3).coerceAtLeast(2), WHITE)
                // Flame tongues & dark smoke flecks
                g.rect(30, 32 - r - 3, 4, 5, FIRE_LIGHT)
                g.rect(32 + r - 1, 30, 5, 4, FIRE_MID)
                g.rect(32 - r - 4, 30, 5, 4, FIRE_MID)
                g.rect(24, 10 - f * 2, 4, 4, BROWN_DARK)
                g.rect(38, 12 - f * 2, 4, 4, BROWN_DARK)
                g.addOutline()
                g.toImageBitmap()
            }
            "water_burst" -> {
                val g = PixelGrid(64, 64)
                val r = 9 + f * 5
                g.ellipse(32, 34, r, (r * 0.72f).toInt(), BLUE_DARK)
                g.ellipse(32, 33, (r - 3).coerceAtLeast(3), (r * 0.55f).toInt().coerceAtLeast(2), BLUE_MID)
                g.ellipse(32, 31, (r - 6).coerceAtLeast(2), (r * 0.35f).toInt().coerceAtLeast(2), BLUE_LIGHT)
                g.rect(26, 26 - f * 2, 3, 4, WATER_HIGHLIGHT)
                g.rect(36, 24 - f * 2, 3, 4, WATER_HIGHLIGHT)
                g.rect(18 - f * 2, 32, 4, 3, BLUE_LIGHT)
                g.rect(42 + f * 2, 32, 4, 3, BLUE_LIGHT)
                g.addOutline()
                g.toImageBitmap()
            }
            "wind_vortex" -> {
                val g = PixelGrid(64, 64)
                val rot = f * 4
                for (ring in listOf(10, 17, 23)) {
                    for (deg in 0 until 240 step 12) {
                        val a = Math.toRadians((deg + rot * 22).toDouble())
                        val px = (32 + kotlin.math.cos(a) * ring).toInt()
                        val py = (32 + kotlin.math.sin(a) * (ring * 0.78)).toInt()
                        val col = if (ring == 10) WHITE else if (ring == 17) GREEN_LIGHT else GREEN_MID
                        g.rect(px, py, 2, 2, col)
                    }
                }
                g.addOutline()
                g.toImageBitmap()
            }
            "earth_shatter" -> {
                val g = PixelGrid(64, 64)
                val spread = f * 3
                // Ground fissure cracks
                g.thickLine(32, 36, 12 - spread, 48, 1, OUTLINE)
                g.thickLine(32, 36, 52 + spread, 48, 1, OUTLINE)
                g.thickLine(32, 36, 32, 16 - spread, 1, OUTLINE)
                // Jagged rock pillars rising
                g.shadedRect(14 - spread, 26 - f * 2, 10, 14, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                g.shadedRect(27, 18 - f * 2, 10, 20, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                g.shadedRect(40 + spread, 26 - f * 2, 10, 14, EARTH_LIGHT, EARTH_MID, EARTH_DARK)
                g.addOutline()
                g.toImageBitmap()
            }
            "fireball" -> {
                val g = PixelGrid(32, 32)
                g.ellipse(16, 16, 10, 10, FIRE_DARK)
                g.ellipse(16, 16, 7, 7, FIRE_MID)
                g.ellipse(15, 15, 4, 4, FIRE_LIGHT)
                g.px(14, 14, WHITE)
                g.addOutline()
                g.toImageBitmap()
            }
            "impact" -> {
                val g = PixelGrid(48, 48)
                val r = 6 + f * 4
                g.ellipse(24, 24, r, r, FIRE_MID)
                g.ellipse(24, 24, r / 2 + 2, r / 2 + 2, LIGHTNING_LIGHT)
                g.px(24, 24, WHITE)
                g.addOutline()
                g.toImageBitmap()
            }
            "heal" -> {
                val g = PixelGrid(48, 48)
                g.ellipse(24, 30, 15, 7, GREEN_DARK)
                g.ellipse(24, 29, 12, 5, GREEN_MID)
                g.rect(22, 12 - f * 2, 4, 12, GREEN_LIGHT)
                g.rect(18, 16 - f * 2, 12, 4, GREEN_LIGHT)
                g.px(14, 14 - f, WHITE); g.px(34, 16 - f, WHITE)
                g.addOutline()
                g.toImageBitmap()
            }
            "buff", "level_up" -> {
                val g = PixelGrid(48, 48)
                g.ellipse(24, 30, 15, 8, GOLD_DARK)
                g.ellipse(24, 29, 12, 6, GOLD_MID)
                g.rect(21, 6, 6, 30, GOLD_LIGHT)
                g.rect(12, 18 - f, 24, 4, WHITE)
                g.addOutline()
                g.toImageBitmap()
            }
            "lightning" -> {
                val g = PixelGrid(64, 64)
                val j = if (f % 2 == 0) 0 else 4
                g.thickLine(34 - j, 4, 22 + j, 24, 2, LIGHTNING_MID)
                g.thickLine(22 + j, 24, 38 - j, 34, 2, LIGHTNING_LIGHT)
                g.thickLine(38 - j, 34, 28 + j, 58, 2, WHITE)
                // Side forks
                g.line(22 + j, 24, 12, 34, LIGHTNING_LIGHT)
                g.line(38 - j, 34, 50, 44, LIGHTNING_MID)
                g.ellipse(30, 56, 8 + f * 2, 4, LIGHTNING_DARK)
                g.addOutline()
                g.toImageBitmap()
            }
            "dark_nova" -> {
                val g = PixelGrid(64, 64)
                val r = 10 + f * 5
                g.ellipse(32, 32, r, r, DARK_SHADOW)
                g.ellipse(32, 32, (r - 4).coerceAtLeast(3), (r - 4).coerceAtLeast(3), DARK_MID)
                g.ellipse(32, 32, (r - 8).coerceAtLeast(2), (r - 8).coerceAtLeast(2), DARK_LIGHT)
                g.rect(30, 32 - r, 4, 4, CRIMSON_LIGHT)
                g.rect(30, 32 + r - 3, 4, 4, CRIMSON_LIGHT)
                g.addOutline()
                g.toImageBitmap()
            }
            "holy_ray" -> {
                val g = PixelGrid(64, 64)
                val w = 6 + (3 - f) * 2
                g.rect(32 - w, 4, w * 2, 52, GOLD_MID)
                g.rect(32 - w / 2, 4, w, 52, GOLD_LIGHT)
                g.rect(31, 4, 2, 52, WHITE)
                g.ellipse(32, 52, 12 + f * 3, 5, GOLD_LIGHT)
                g.addOutline()
                g.toImageBitmap()
            }
            "dodge_dust" -> {
                val g = PixelGrid(32, 24)
                g.ellipse(12 - f, 14, 6, 4, CREAM)
                g.ellipse(20 + f, 12, 5, 4, WHITE)
                g.addOutline()
                g.toImageBitmap()
            }
            else -> {
                val g = PixelGrid(32, 32)
                g.ellipse(16, 16, 10, 10, BLUE_LIGHT)
                g.ellipse(16, 16, 5, 5, WHITE)
                g.addOutline()
                g.toImageBitmap()
            }
        }
    }

    /**
     * 32x32 Item Icons (Art Bible Sec 10): 1px outline, 3-tone shading, diagonal/iconic silhouettes.
     */
    fun drawItemIcon(item: GameItem): ImageBitmap {
        val g = PixelGrid(32, 32)
        val elLight = when (item.element) {
            ElementType.FIRE -> FIRE_LIGHT
            ElementType.WATER -> BLUE_LIGHT
            ElementType.WIND -> GREEN_LIGHT
            ElementType.LIGHTNING -> LIGHTNING_LIGHT
            ElementType.DARK -> DARK_LIGHT
            ElementType.HOLY -> GOLD_LIGHT
            else -> STEEL_LIGHT
        }
        val elMid = when (item.element) {
            ElementType.FIRE -> FIRE_MID
            ElementType.WATER -> BLUE_MID
            ElementType.WIND -> GREEN_MID
            ElementType.LIGHTNING -> LIGHTNING_MID
            ElementType.DARK -> DARK_MID
            ElementType.HOLY -> GOLD_MID
            else -> STEEL_MID
        }

        when (item.category) {
            ItemCategory.WEAPON -> {
                when {
                    item.id.contains("staff") -> {
                        g.line(8, 25, 22, 11, EARTH_DARK)
                        g.line(9, 25, 23, 11, EARTH_MID)
                        g.ellipse(23, 9, 5, 5, elMid)
                        g.ellipse(22, 8, 2, 2, elLight)
                    }
                    item.id.contains("bow") -> {
                        for (y in 6..25) {
                            val x = 12 + ((y - 16) * (y - 16)) / 24
                            g.rect(x, y, 2, 2, EARTH_MID)
                        }
                        g.line(16, 6, 16, 25, CREAM)
                        g.line(10, 16, 24, 16, STEEL_LIGHT)
                    }
                    item.id.contains("dagger") -> {
                        g.line(10, 22, 22, 10, elLight)
                        g.line(11, 22, 23, 10, elMid)
                        g.rect(8, 20, 5, 3, GOLD_MID)
                        g.rect(6, 23, 3, 3, BROWN_DARK)
                    }
                    else -> {
                        val bladeCol = if (item.id.contains("wooden")) EARTH_MID else elLight
                        val shadeCol = if (item.id.contains("wooden")) EARTH_DARK else elMid
                        for (i in 0..14) {
                            g.px(10 + i, 21 - i, bladeCol)
                            g.px(11 + i, 21 - i, shadeCol)
                            g.px(10 + i, 20 - i, WHITE)
                        }
                        g.rect(8, 19, 6, 3, GOLD_MID)
                        g.rect(6, 22, 3, 4, BROWN_MID)
                    }
                }
            }
            ItemCategory.ARMOR -> {
                val main = when {
                    item.id.contains("robe") -> BLUE_MID
                    item.id.contains("plate") -> GOLD_MID
                    item.id.contains("iron") || item.id.contains("chain") -> STEEL_MID
                    else -> EARTH_MID
                }
                val hi = when {
                    item.id.contains("robe") -> BLUE_LIGHT
                    item.id.contains("plate") -> GOLD_LIGHT
                    item.id.contains("iron") || item.id.contains("chain") -> STEEL_LIGHT
                    else -> EARTH_LIGHT
                }
                g.rect(8, 7, 16, 18, main)
                g.rect(5, 8, 4, 8, main); g.rect(23, 8, 4, 8, main)
                g.rect(10, 9, 6, 12, hi)
                g.rect(13, 6, 6, 3, OUTLINE)
            }
            ItemCategory.HELM -> {
                when {
                    item.id.contains("crown") -> {
                        g.rect(7, 15, 18, 9, GOLD_MID)
                        g.rect(7, 10, 4, 6, GOLD_LIGHT)
                        g.rect(14, 8, 4, 8, GOLD_LIGHT)
                        g.rect(21, 10, 4, 6, GOLD_LIGHT)
                        g.rect(14, 18, 4, 4, CRIMSON_LIGHT)
                    }
                    item.id.contains("hat") -> {
                        g.ellipse(16, 22, 12, 4, DARK_MID)
                        g.ellipse(16, 14, 6, 8, DARK_LIGHT)
                    }
                    else -> {
                        val col = if (item.id.contains("iron")) STEEL_MID else EARTH_MID
                        g.ellipse(16, 16, 9, 9, col)
                        g.rect(10, 17, 12, 4, OUTLINE)
                    }
                }
            }
            ItemCategory.BOOTS -> {
                val col = if (item.id.contains("iron")) STEEL_MID else if (item.id.contains("speed")) BLUE_MID else EARTH_MID
                g.rect(9, 8, 7, 15, col)
                g.rect(9, 19, 14, 6, col)
                g.rect(10, 9, 3, 9, WHITE)
            }
            ItemCategory.ACCESSORY -> {
                if (item.id.contains("ring")) {
                    g.ellipse(16, 17, 8, 8, GOLD_MID)
                    g.ellipse(16, 17, 4, 4, 0)
                    g.ellipse(16, 9, 3, 3, elLight)
                } else {
                    g.line(10, 7, 16, 14, GOLD_LIGHT)
                    g.line(22, 7, 16, 14, GOLD_LIGHT)
                    g.ellipse(16, 19, 6, 7, elMid)
                    g.ellipse(15, 17, 3, 4, elLight)
                }
            }
            ItemCategory.CONSUMABLE -> {
                when {
                    item.id.contains("bread") || item.id.contains("meat") || item.id.contains("soup") -> {
                        g.ellipse(16, 17, 10, 7, EARTH_MID)
                        g.ellipse(15, 15, 7, 4, EARTH_LIGHT)
                        if (item.id.contains("soup")) g.ellipse(16, 16, 7, 3, FIRE_LIGHT)
                    }
                    item.id.contains("scroll") -> {
                        g.rect(8, 8, 16, 16, CREAM)
                        g.rect(6, 7, 20, 3, GOLD_MID); g.rect(6, 22, 20, 3, GOLD_MID)
                        g.rect(12, 13, 8, 5, if (item.id.contains("teleport")) BLUE_MID else DARK_LIGHT)
                    }
                    else -> {
                        val liq = when {
                            item.id.contains("health") -> CRIMSON_LIGHT
                            item.id.contains("mana") -> BLUE_MID
                            item.id.contains("stamina") -> LIGHTNING_MID
                            item.id.contains("antidote") -> GREEN_MID
                            else -> DARK_LIGHT
                        }
                        g.rect(13, 6, 6, 5, CREAM)
                        g.ellipse(16, 18, 8, 8, liq)
                        g.rect(12, 15, 3, 3, WHITE)
                    }
                }
            }
            ItemCategory.MATERIAL -> {
                when {
                    item.id.contains("ingot") -> {
                        g.rect(6, 12, 20, 10, STEEL_MID)
                        g.rect(8, 10, 16, 5, STEEL_LIGHT)
                    }
                    item.id.contains("herb") -> {
                        g.ellipse(13, 18, 5, 7, GREEN_MID)
                        g.ellipse(19, 15, 5, 7, if (item.id.contains("magic")) BLUE_LIGHT else GREEN_LIGHT)
                    }
                    item.id.contains("scale") || item.id.contains("stone") || item.id.contains("core") -> {
                        g.ellipse(16, 16, 8, 9, if (item.id.contains("dragon")) FIRE_MID else if (item.id.contains("magic")) DARK_LIGHT else STEEL_MID)
                        g.ellipse(14, 14, 3, 4, WHITE)
                    }
                    else -> {
                        g.ellipse(16, 17, 8, 7, EARTH_MID)
                        g.ellipse(14, 15, 4, 3, EARTH_LIGHT)
                    }
                }
            }
            ItemCategory.QUEST -> {
                if (item.id.contains("key")) {
                    g.ellipse(11, 16, 5, 5, GOLD_LIGHT)
                    g.rect(16, 15, 10, 3, GOLD_MID)
                    g.rect(22, 18, 3, 4, GOLD_MID)
                } else {
                    g.rect(8, 8, 16, 16, GOLD_LIGHT)
                    g.rect(11, 11, 10, 10, if (item.id.contains("demon")) DARK_LIGHT else GOLD_MID)
                }
            }
        }
        g.addOutline(if (item.category == ItemCategory.QUEST) GOLD_DARK else OUTLINE)
        return g.toImageBitmap()
    }
}
