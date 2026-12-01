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

internal object PixelWorldAndItems {

    fun drawTile(type: TileType, variant: Int): ImageBitmap {
        val g = PixelGrid(32, 32)
        val f = ((variant % 6) + 6) % 6
        when (type) {
            TileType.GRASS -> {
                // R2 clustered multi-tone grass
                g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
                val ox = (f * 5) % 16
                val oy = (f * 7) % 16
                g.ellipse(8 + ox / 2, 10 + oy / 2, 6, 4, ColorHex.GRASS_LIGHT)
                g.ellipse(22 - ox / 2, 22 - oy / 2, 5, 4, ColorHex.GRASS_DARK)
                g.rect(4, 22, 3, 2, ColorHex.GRASS_HILIGHT)
                g.rect(20, 6, 4, 2, ColorHex.GRASS_LIGHT)
                g.px(14, 15, ColorHex.GRASS_DARK); g.px(15, 14, ColorHex.GRASS_HILIGHT)
                g.px(26, 26, ColorHex.GRASS_DARK); g.px(6, 5, ColorHex.GRASS_HILIGHT)
            }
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
            TileType.DIRT_PATH -> {
                // R2 dusty textured brown dirt path with grass edge flecks
                g.rect(0, 0, 32, 32, EARTH_MID)
                g.ellipse(10, 12, 6, 4, EARTH_LIGHT)
                g.ellipse(22, 22, 5, 3, EARTH_DARK)
                g.rect(5, 24, 3, 2, EARTH_LIGHT)
                g.rect(23, 7, 4, 2, EARTH_LIGHT)
                g.px(15, 16, BROWN_DARK); g.px(16, 16, BROWN_DARK)
                if (f % 2 == 0) {
                    g.px(2, 2, ColorHex.GRASS_BASE); g.px(29, 29, ColorHex.GRASS_BASE)
                }
            }
            TileType.STONE_PATH -> {
                g.rect(0, 0, 32, 32, STEEL_DARK)
                g.rect(1, 1, 14, 14, STEEL_MID); g.rect(17, 1, 14, 14, STEEL_MID)
                g.rect(1, 17, 14, 14, STEEL_MID); g.rect(17, 17, 14, 14, STEEL_MID)
                g.rect(2, 2, 6, 2, STEEL_LIGHT); g.rect(18, 18, 6, 2, STEEL_LIGHT)
                g.rect(18, 3, 4, 2, STEEL_LIGHT); g.rect(3, 19, 5, 2, STEEL_LIGHT)
            }
            TileType.TREE -> {
                // R2 lush rounded canopy tree with trunk & soft ground shadow
                g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
                g.ellipse(16, 28, 9, 3, ColorHex.FOREST_SHADOW)
                g.rect(12, 19, 8, 10, EARTH_DARK)
                g.rect(14, 19, 3, 9, EARTH_MID)
                g.ellipse(16, 13, 13, 11, OUTLINE)
                g.ellipse(16, 13, 12, 10, ColorHex.FOREST_BASE)
                g.ellipse(15, 11, 10, 8, ColorHex.GRASS_BASE)
                g.ellipse(13, 8, 6, 4, ColorHex.GRASS_HILIGHT)
                g.px(10, 14, ColorHex.GRASS_LIGHT); g.px(21, 15, ColorHex.FOREST_SHADOW)
            }
            TileType.ROCK -> {
                // R2 clustered grey-brown boulders
                g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
                g.ellipse(16, 25, 11, 4, ColorHex.FOREST_SHADOW)
                g.ellipse(15, 18, 11, 8, OUTLINE)
                g.ellipse(15, 18, 10, 7, STEEL_DARK)
                g.ellipse(14, 16, 8, 5, STEEL_MID)
                g.rect(9, 12, 7, 3, STEEL_LIGHT)
                g.ellipse(23, 21, 5, 4, EARTH_DARK)
                g.ellipse(22, 20, 3, 2, BROWN_LIGHT)
            }
            TileType.WATER -> {
                // 6-frame smooth animated water waves
                g.rect(0, 0, 32, 32, BLUE_MID)
                val shift = f * 5
                for (row in 0..3) {
                    val y = 4 + row * 8
                    val rx = (shift + row * 9) % 32
                    g.rect(rx % 24, y, 7, 2, BLUE_LIGHT)
                    g.rect((rx + 2) % 26, y - 1, 3, 1, WHITE)
                    g.rect((rx + 14) % 24, y + 3, 6, 2, BLUE_DARK)
                }
            }
            TileType.SHORELINE_WATER -> {
                // 6-frame animated beach shoreline waves with white foam surf
                g.rect(0, 0, 32, 32, BLUE_MID)
                val tide = when (f) {
                    0 -> 0; 1 -> 1; 2 -> 2; 3 -> 2; 4 -> 1; else -> 0
                }
                g.rect(0, 0, 32, 6 + tide, ColorHex.SAND_LIGHT)
                g.rect(0, 5 + tide, 32, 2, ColorHex.SAND_MID)
                // Animated white surf line
                g.rect(0, 7 + tide, 32, 2, WHITE)
                g.rect((f * 5) % 22, 9 + tide, 10, 2, BLUE_LIGHT)
                g.rect(((f * 5) + 16) % 24, 16 + tide, 8, 2, WHITE)
                g.rect(((f * 4) + 6) % 22, 23, 9, 2, BLUE_LIGHT)
                g.rect(((f * 3) + 18) % 24, 27, 7, 2, BLUE_DARK)
            }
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
            TileType.GRAND_GATE -> {
                // Monumental walkable city gate archway threshold
                g.rect(0, 0, 32, 32, STEEL_DARK)
                g.rect(2, 2, 28, 28, STEEL_MID)
                // Left & right stone gate towers/pillars
                g.rect(0, 0, 6, 32, BROWN_DARK); g.rect(1, 2, 4, 28, BROWN_LIGHT)
                g.rect(26, 0, 6, 32, BROWN_DARK); g.rect(27, 2, 4, 28, BROWN_LIGHT)
                // Top archway lintel + golden crest
                g.rect(0, 0, 32, 6, GOLD_DARK); g.rect(2, 1, 28, 4, GOLD_MID)
                g.rect(13, 1, 6, 4, CRIMSON_LIGHT)
                // Arch threshold markings
                g.rect(8, 12, 16, 16, EARTH_LIGHT)
                g.rect(10, 14, 12, 12, CREAM)
            }
            TileType.MARKET_STALL -> {
                g.rect(0, 0, 32, 32, BROWN_LIGHT)
                g.rect(2, 18, 28, 12, EARTH_DARK)
                g.rect(4, 20, 24, 6, EARTH_MID)
                // Striped market awning
                for (x in 2..26 step 6) {
                    val stripe = if ((x / 6) % 2 == 0) CRIMSON_LIGHT else CREAM
                    g.rect(x, 3, 6, 14, stripe)
                }
                g.rect(2, 15, 28, 2, CRIMSON_DARK)
                g.rect(7, 19, 5, 4, GOLD_LIGHT); g.rect(19, 19, 5, 4, GREEN_MID)
            }
            TileType.INTERIOR_FLOOR -> {
                g.rect(0, 0, 32, 32, EARTH_DARK)
                for (y in 0 until 32 step 8) {
                    g.rect(0, y, 32, 7, EARTH_MID)
                    g.rect(1, y + 1, 14, 3, EARTH_LIGHT)
                    g.rect(17, y + 1, 13, 3, EARTH_LIGHT)
                    g.rect(15, y, 1, 8, BROWN_DARK)
                }
            }
            TileType.INTERIOR_WALL -> {
                g.rect(0, 0, 32, 32, BROWN_DARK)
                g.rect(1, 2, 30, 18, CREAM)
                g.rect(1, 20, 30, 11, BROWN_MID)
                g.rect(0, 0, 32, 3, EARTH_DARK)
                if (f % 2 == 0) {
                    g.rect(10, 6, 12, 10, BLUE_LIGHT)
                    g.rect(15, 6, 2, 10, BROWN_DARK)
                    g.rect(10, 10, 12, 2, BROWN_DARK)
                }
            }
            TileType.INTERIOR_RUG -> {
                g.rect(0, 0, 32, 32, CRIMSON_MID)
                g.rect(2, 2, 28, 28, CRIMSON_LIGHT)
                g.rect(4, 4, 24, 24, GOLD_MID)
                g.rect(6, 6, 20, 20, CRIMSON_MID)
                g.rect(12, 12, 8, 8, GOLD_LIGHT)
            }
            TileType.TABLE_CHAIR -> {
                g.rect(0, 0, 32, 32, ColorHex.GRASS_BASE)
                // Stools
                g.rect(3, 13, 5, 6, EARTH_DARK); g.rect(4, 14, 3, 4, EARTH_LIGHT)
                g.rect(24, 13, 5, 6, EARTH_DARK); g.rect(25, 14, 3, 4, EARTH_LIGHT)
                // Wooden table
                g.rect(9, 8, 14, 15, BROWN_DARK)
                g.rect(10, 9, 12, 11, EARTH_LIGHT)
                g.rect(12, 12, 3, 3, CREAM); g.rect(17, 13, 3, 3, GOLD_LIGHT)
            }
            TileType.BED -> {
                g.rect(0, 0, 32, 32, EARTH_MID)
                g.rect(6, 3, 20, 26, BROWN_DARK)
                g.rect(8, 5, 16, 7, WHITE) // pillow
                g.rect(8, 12, 16, 15, CRIMSON_MID)
                g.rect(9, 14, 14, 10, CRIMSON_LIGHT)
            }
            TileType.ANVIL_FORGE -> {
                g.rect(0, 0, 32, 32, EARTH_DARK)
                g.rect(4, 4, 24, 10, STEEL_DARK)
                g.ellipse(16, 9, 6, 4, FIRE_MID)
                g.ellipse(16, 9, 3, 2, LIGHTNING_LIGHT)
                // Anvil
                g.rect(8, 18, 16, 6, STEEL_MID)
                g.rect(12, 24, 8, 5, STEEL_DARK)
                g.rect(9, 18, 12, 2, STEEL_LIGHT)
            }
            TileType.HOUSE_WALL -> {
                g.rect(0, 0, 32, 32, CREAM)
                g.rect(0, 0, 32, 4, BROWN_MID)
                g.rect(0, 28, 32, 4, BROWN_DARK)
                g.rect(10, 10, 12, 10, BLUE_LIGHT)
                g.rect(15, 10, 2, 10, BROWN_MID)
                g.rect(10, 14, 12, 2, BROWN_MID)
            }
            TileType.HOUSE_ROOF -> {
                g.rect(0, 0, 32, 32, CRIMSON_MID)
                for (y in 0 until 32 step 8) {
                    g.rect(0, y, 32, 2, CRIMSON_DARK)
                    g.rect(0, y + 2, 32, 2, CRIMSON_LIGHT)
                }
            }
            TileType.HOUSE_DOOR -> {
                g.rect(0, 0, 32, 32, CREAM)
                g.rect(6, 3, 20, 29, OUTLINE)
                g.rect(7, 4, 18, 28, EARTH_DARK)
                g.rect(9, 6, 14, 24, EARTH_MID)
                g.rect(19, 17, 3, 3, GOLD_LIGHT)
                g.rect(11, 8, 10, 3, GOLD_MID)
            }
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
            TileType.CITY_BRICK -> {
                g.rect(0, 0, 32, 32, BROWN_MID)
                g.rect(0, 0, 32, 15, BROWN_LIGHT)
                g.rect(15, 0, 2, 15, BROWN_DARK); g.rect(0, 15, 32, 2, BROWN_DARK)
            }
            TileType.MAGIC_PILLAR -> {
                g.rect(0, 0, 32, 32, STEEL_DARK)
                g.rect(8, 2, 16, 28, DARK_MID)
                g.rect(10, 4, 12, 24, STEEL_MID)
                g.ellipse(16, 12, 4, 4, BLUE_LIGHT)
            }
            TileType.BOOKSHELF -> {
                g.rect(0, 0, 32, 32, BROWN_DARK)
                g.rect(2, 2, 28, 28, EARTH_DARK)
                g.rect(4, 5, 5, 9, CRIMSON_MID); g.rect(10, 5, 4, 9, BLUE_MID)
                g.rect(16, 5, 6, 9, GREEN_MID); g.rect(23, 5, 4, 9, GOLD_MID)
                g.rect(4, 18, 7, 9, DARK_LIGHT); g.rect(13, 18, 5, 9, FIRE_MID)
                g.rect(20, 18, 7, 9, STEEL_LIGHT)
            }
            TileType.SHOP_COUNTER -> {
                g.rect(0, 0, 32, 32, BROWN_LIGHT)
                g.rect(0, 8, 32, 18, EARTH_DARK)
                g.rect(2, 10, 28, 6, EARTH_LIGHT)
                g.rect(6, 6, 5, 5, GOLD_LIGHT)
            }
            TileType.GUILD_EMBLEM -> {
                g.rect(0, 0, 32, 32, BROWN_MID)
                g.ellipse(16, 16, 11, 11, GOLD_MID)
                g.ellipse(16, 16, 7, 7, CRIMSON_MID)
                g.rect(15, 8, 2, 16, WHITE)
            }
            TileType.DUNGEON_FLOOR -> {
                g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
                g.rect(2, 2, 12, 12, ColorHex.DUNGEON_TILE_MID)
                g.rect(18, 16, 11, 12, ColorHex.DUNGEON_TILE_MID)
                g.px(7, 22, OUTLINE)
            }
            TileType.DUNGEON_WALL -> {
                g.rect(0, 0, 32, 32, OUTLINE)
                g.rect(1, 1, 30, 14, STEEL_DARK)
                g.rect(1, 17, 14, 14, STEEL_DARK); g.rect(17, 17, 14, 14, STEEL_DARK)
                g.rect(2, 2, 12, 3, STEEL_MID)
            }
            TileType.TORCH -> {
                g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
                g.rect(14, 14, 4, 14, EARTH_DARK)
                val flicker = if (f % 2 == 0) 0 else 1
                g.ellipse(16, 10 - flicker, 5, 6, FIRE_MID)
                g.ellipse(16, 11 - flicker, 3, 4, FIRE_LIGHT)
                g.px(16, 12 - flicker, WHITE)
            }
            TileType.STAIRS -> {
                g.rect(0, 0, 32, 32, STEEL_DARK)
                for (y in 2 until 30 step 6) {
                    g.rect(4, y, 24, 4, STEEL_MID)
                    g.rect(4, y, 24, 1, STEEL_LIGHT)
                }
            }
            TileType.CHEST_CLOSED -> {
                g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
                g.rect(5, 8, 22, 17, EARTH_DARK)
                g.rect(7, 10, 18, 13, EARTH_MID)
                g.rect(5, 14, 22, 3, GOLD_MID)
                g.rect(14, 14, 4, 5, GOLD_LIGHT)
            }
            TileType.CHEST_OPEN -> {
                g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
                g.rect(5, 13, 22, 12, EARTH_DARK)
                g.rect(7, 14, 18, 9, OUTLINE)
                g.rect(5, 6, 22, 6, GOLD_MID)
            }
            TileType.SPIKE_TRAP -> {
                g.rect(0, 0, 32, 32, ColorHex.DUNGEON_FLOOR_BASE)
                for (sx in 6..22 step 8) {
                    g.rect(sx, 10, 4, 12, STEEL_MID)
                    g.rect(sx + 1, 7, 2, 4, WHITE)
                }
            }
            TileType.PORTAL -> {
                g.rect(0, 0, 32, 32, OUTLINE)
                val pulse = if (f % 2 == 0) 0 else 1
                g.ellipse(16, 16, 13 - pulse, 13 - pulse, DARK_MID)
                g.ellipse(16, 16, 9, 9, DARK_LIGHT)
                g.ellipse(16, 16, 5 + pulse, 5 + pulse, BLUE_LIGHT)
                g.px(16, 16, WHITE)
            }
            TileType.SAND -> {
                g.rect(0, 0, 32, 32, EARTH_LIGHT)
                g.rect(6, 10, 5, 2, EARTH_MID)
                g.rect(20, 22, 6, 2, GOLD_LIGHT)
            }
            TileType.DUNE -> {
                g.rect(0, 0, 32, 32, EARTH_MID)
                g.ellipse(16, 18, 15, 10, EARTH_DARK)
                g.ellipse(15, 15, 12, 7, EARTH_LIGHT)
            }
            TileType.CACTUS -> {
                g.rect(0, 0, 32, 32, EARTH_LIGHT)
                g.rect(13, 6, 6, 22, GREEN_DARK)
                g.rect(14, 7, 3, 20, GREEN_MID)
                g.rect(7, 12, 6, 4, GREEN_DARK); g.rect(7, 9, 3, 4, GREEN_MID)
                g.rect(19, 14, 6, 4, GREEN_DARK); g.rect(22, 10, 3, 5, GREEN_MID)
            }
            TileType.OASIS -> {
                g.rect(0, 0, 32, 32, BLUE_LIGHT)
                g.rect(4, 6, 24, 20, BLUE_MID)
                g.rect(6 + (f * 3) % 14, 12, 8, 2, WHITE)
            }
            TileType.DESERT_TENT -> {
                g.rect(0, 0, 32, 32, EARTH_LIGHT)
                g.ellipse(16, 20, 14, 10, CREAM)
                g.rect(13, 16, 6, 14, BROWN_DARK)
            }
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
