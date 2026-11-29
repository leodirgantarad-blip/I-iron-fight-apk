package com.example.pixel

import androidx.compose.ui.graphics.ImageBitmap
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
import com.example.pixel.PixelGrid.Companion.LIGHTNING_LIGHT
import com.example.pixel.PixelGrid.Companion.LIGHTNING_MID
import com.example.pixel.PixelGrid.Companion.OUTLINE
import com.example.pixel.PixelGrid.Companion.STEEL_DARK
import com.example.pixel.PixelGrid.Companion.STEEL_LIGHT
import com.example.pixel.PixelGrid.Companion.STEEL_MID
import com.example.pixel.PixelGrid.Companion.WHITE

internal object PixelWorldAndItems {

    fun drawTile(type: TileType, variant: Int): ImageBitmap {
        val g = PixelGrid(32, 32)
        when (type) {
            TileType.GRASS -> {
                g.rect(0, 0, 32, 32, GREEN_MID)
                g.rect((variant * 7) % 24 + 2, (variant * 11) % 24 + 2, 3, 2, GREEN_LIGHT)
                g.rect((variant * 13 + 5) % 24 + 2, (variant * 5 + 9) % 24 + 2, 2, 3, GREEN_DARK)
            }
            TileType.GRASS_FLOWER -> {
                g.rect(0, 0, 32, 32, GREEN_MID)
                g.rect(6, 8, 3, 3, GOLD_LIGHT); g.px(7, 9, FIRE_MID)
                g.rect(20, 18, 3, 3, WHITE); g.px(21, 19, BLUE_MID)
                g.rect(12, 24, 2, 2, GREEN_DARK)
            }
            TileType.DIRT_PATH -> {
                g.rect(0, 0, 32, 32, EARTH_MID)
                g.rect(4, 6, 4, 2, EARTH_LIGHT)
                g.rect(18, 20, 5, 2, EARTH_DARK)
                g.rect(11, 14, 3, 2, EARTH_LIGHT)
            }
            TileType.STONE_PATH -> {
                g.rect(0, 0, 32, 32, STEEL_DARK)
                g.rect(1, 1, 14, 14, STEEL_MID); g.rect(17, 1, 14, 14, STEEL_MID)
                g.rect(1, 17, 14, 14, STEEL_MID); g.rect(17, 17, 14, 14, STEEL_MID)
                g.rect(2, 2, 5, 2, STEEL_LIGHT); g.rect(18, 18, 6, 2, STEEL_LIGHT)
            }
            TileType.TREE -> {
                g.rect(0, 0, 32, 32, GREEN_MID)
                g.rect(12, 20, 8, 11, EARTH_DARK)
                g.ellipse(16, 13, 13, 11, GREEN_DARK)
                g.ellipse(15, 11, 10, 8, GREEN_MID)
                g.ellipse(13, 8, 6, 4, GREEN_LIGHT)
            }
            TileType.ROCK -> {
                g.rect(0, 0, 32, 32, GREEN_MID)
                g.ellipse(16, 18, 11, 9, STEEL_DARK)
                g.ellipse(15, 16, 9, 7, STEEL_MID)
                g.rect(10, 12, 6, 3, STEEL_LIGHT)
            }
            TileType.WATER -> {
                g.rect(0, 0, 32, 32, BLUE_MID)
                val shift = (variant % 2) * 4
                g.rect(4 + shift, 8, 8, 2, BLUE_LIGHT)
                g.rect(16 - shift, 22, 9, 2, BLUE_LIGHT)
                g.rect(2, 16, 6, 2, BLUE_DARK)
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
            TileType.HOUSE_WALL -> {
                g.rect(0, 0, 32, 32, CREAM)
                g.rect(0, 0, 32, 4, BROWN_MID)
                g.rect(0, 28, 32, 4, BROWN_DARK)
                g.rect(10, 10, 12, 10, BLUE_LIGHT) // Window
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
                g.rect(7, 4, 18, 28, EARTH_DARK)
                g.rect(9, 6, 14, 24, EARTH_MID)
                g.rect(19, 17, 3, 3, GOLD_LIGHT)
            }
            TileType.FENCE -> {
                g.rect(0, 0, 32, 32, GREEN_MID)
                g.rect(3, 8, 5, 20, EARTH_MID); g.rect(24, 8, 5, 20, EARTH_MID)
                g.rect(0, 12, 32, 4, EARTH_LIGHT); g.rect(0, 20, 32, 4, EARTH_DARK)
            }
            TileType.SIGNPOST -> {
                g.rect(0, 0, 32, 32, GREEN_MID)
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
                g.ellipse(16, 10, 5, 6, FIRE_MID)
                g.ellipse(16, 11, 3, 4, FIRE_LIGHT)
                g.px(16, 12, WHITE)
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
                g.ellipse(16, 16, 13, 13, DARK_MID)
                g.ellipse(16, 16, 9, 9, DARK_LIGHT)
                g.ellipse(16, 16, 5, 5, BLUE_LIGHT)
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
                g.rect(8, 12, 8, 2, WHITE)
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
    }

    fun drawVfx(type: String, frame: Int): ImageBitmap {
        return when (type) {
            "slash" -> {
                val g = PixelGrid(48, 48)
                val shift = frame * 4
                g.ellipse(24 + shift / 2, 24, 16, 10, WHITE)
                g.ellipse(22 + shift / 2, 24, 12, 6, GOLD_LIGHT)
                g.toImageBitmap()
            }
            "fireball" -> {
                val g = PixelGrid(32, 32)
                g.ellipse(16, 16, 10, 10, FIRE_DARK)
                g.ellipse(16, 16, 7, 7, FIRE_MID)
                g.ellipse(15, 15, 4, 4, FIRE_LIGHT)
                g.px(14, 14, WHITE)
                g.toImageBitmap()
            }
            "impact" -> {
                val g = PixelGrid(48, 48)
                val r = 6 + (frame % 4) * 4
                g.ellipse(24, 24, r, r, FIRE_MID)
                g.ellipse(24, 24, r / 2 + 2, r / 2 + 2, LIGHTNING_LIGHT)
                g.toImageBitmap()
            }
            "heal" -> {
                val g = PixelGrid(48, 48)
                g.ellipse(24, 28, 16, 8, GREEN_MID)
                g.rect(22, 12 - (frame % 4) * 2, 4, 12, GREEN_LIGHT)
                g.rect(18, 16 - (frame % 4) * 2, 12, 4, GREEN_LIGHT)
                g.toImageBitmap()
            }
            "buff", "level_up" -> {
                val g = PixelGrid(48, 48)
                g.ellipse(24, 28, 16, 10, GOLD_MID)
                g.rect(21, 6, 6, 32, GOLD_LIGHT)
                g.rect(12, 18, 24, 4, WHITE)
                g.toImageBitmap()
            }
            "lightning" -> {
                val g = PixelGrid(48, 48)
                g.line(24, 2, 16, 20, LIGHTNING_MID)
                g.line(16, 20, 28, 24, LIGHTNING_LIGHT)
                g.line(28, 24, 20, 44, WHITE)
                g.toImageBitmap()
            }
            "dodge_dust" -> {
                val g = PixelGrid(32, 24)
                g.ellipse(12, 14, 6, 4, CREAM)
                g.ellipse(20, 12, 5, 4, WHITE)
                g.toImageBitmap()
            }
            else -> {
                val g = PixelGrid(32, 32)
                g.ellipse(16, 16, 10, 10, BLUE_LIGHT)
                g.ellipse(16, 16, 5, 5, WHITE)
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
