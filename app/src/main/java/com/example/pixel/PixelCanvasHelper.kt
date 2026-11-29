package com.example.pixel

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.abs

/**
 * Low-level 16-bit pixel drawing primitive helper.
 * Zero anti-aliasing, strict 1px #1A0F05 outline, 3-tone cluster shading.
 */
internal class PixelGrid(val w: Int, val h: Int) {
    private val pixels = IntArray(w * h)

    companion object {
        const val OUTLINE = 0xFF1A0F05.toInt()
        const val WHITE = 0xFFF5F0E5.toInt()
        const val GOLD_LIGHT = 0xFFFFE9B0.toInt()
        const val GOLD_MID = 0xFFC9A94A.toInt()
        const val GOLD_DARK = 0xFF8B6A2E.toInt()
        const val STEEL_LIGHT = 0xFFE2E6EA.toInt()
        const val STEEL_MID = 0xFFB0B0B0.toInt()
        const val STEEL_DARK = 0xFF5C5C66.toInt()
        const val CRIMSON_LIGHT = 0xFFC43A1A.toInt()
        const val CRIMSON_MID = 0xFF8B2E2E.toInt()
        const val CRIMSON_DARK = 0xFF521818.toInt()
        const val BLUE_LIGHT = 0xFF7DD8F0.toInt()
        const val BLUE_MID = 0xFF3DA5D9.toInt()
        const val BLUE_DARK = 0xFF1F5F8B.toInt()
        const val GREEN_LIGHT = 0xFFB0F0B0.toInt()
        const val GREEN_MID = 0xFF7DD87D.toInt()
        const val GREEN_DARK = 0xFF3A8C3A.toInt()
        const val EARTH_LIGHT = 0xFFD4A574.toInt()
        const val EARTH_MID = 0xFFA67C52.toInt()
        const val EARTH_DARK = 0xFF6B4A2E.toInt()
        const val BROWN_LIGHT = 0xFF8B6A4A.toInt()
        const val BROWN_MID = 0xFF5C4030.toInt()
        const val BROWN_DARK = 0xFF3A2A1A.toInt()
        const val DARK_LIGHT = 0xFF7B4DA8.toInt()
        const val DARK_MID = 0xFF4A2C6B.toInt()
        const val DARK_SHADOW = 0xFF2A1A3D.toInt()
        const val FIRE_LIGHT = 0xFFFFB347.toInt()
        const val FIRE_MID = 0xFFFF6B2B.toInt()
        const val FIRE_DARK = 0xFFC43A1A.toInt()
        const val LIGHTNING_LIGHT = 0xFFFFF28A.toInt()
        const val LIGHTNING_MID = 0xFFFFD93D.toInt()
        const val LIGHTNING_DARK = 0xFFB8951A.toInt()
        const val CREAM = 0xFFE8D4A2.toInt()
    }

    fun px(x: Int, y: Int, color: Int) {
        if (x in 0 until w && y in 0 until h) {
            pixels[y * w + x] = color
        }
    }

    fun get(x: Int, y: Int): Int =
        if (x in 0 until w && y in 0 until h) pixels[y * w + x] else 0

    fun rect(x: Int, y: Int, rw: Int, rh: Int, color: Int) {
        for (yy in y until y + rh) {
            for (xx in x until x + rw) {
                px(xx, yy, color)
            }
        }
    }

    fun ellipse(cx: Int, cy: Int, rx: Int, ry: Int, color: Int) {
        if (rx <= 0 || ry <= 0) return
        for (yy in cy - ry..cy + ry) {
            for (xx in cx - rx..cx + rx) {
                val dx = (xx - cx).toFloat() / rx
                val dy = (yy - cy).toFloat() / ry
                if (dx * dx + dy * dy <= 1.0f) {
                    px(xx, yy, color)
                }
            }
        }
    }

    fun line(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx - dy
        while (true) {
            px(cx, cy, color)
            if (cx == x1 && cy == y1) break
            val e2 = 2 * err
            if (e2 > -dy) { err -= dy; cx += sx }
            if (e2 < dx) { err += dx; cy += sy }
        }
    }

    /**
     * Adds crisp 1-pixel outline (#1A0F05) around non-transparent pixels.
     */
    fun addOutline(outlineColor: Int = OUTLINE) {
        val copy = pixels.copyOf()
        for (y in 0 until h) {
            for (x in 0 until w) {
                if (copy[y * w + x] != 0) continue
                val hasNeighbor =
                    (x > 0 && copy[y * w + (x - 1)] != 0) ||
                    (x < w - 1 && copy[y * w + (x + 1)] != 0) ||
                    (y > 0 && copy[(y - 1) * w + x] != 0) ||
                    (y < h - 1 && copy[(y + 1) * w + x] != 0)
                if (hasNeighbor) {
                    pixels[y * w + x] = outlineColor
                }
            }
        }
    }

    fun toImageBitmap(): ImageBitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, w, 0, 0, w, h)
        return bmp.asImageBitmap()
    }
}
