package com.example.pixel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.UiGold
import com.example.ui.theme.UiShadow

/**
 * High-resolution comic artbook R4 illustration renderer:
 * - Bold black comic outlines, tiered warm cel shading
 * - Fiery orange-yellow sky + dark black mountain silhouettes
 * - Ksatria Tengkorak Emas: gold-armored knight with beaked skull helm,
 *   glowing red eyes, long crimson cape, and red-white greatsword in left hand.
 */
@Composable
fun CutsceneR4Illustration(
    chapter: Int,
    sceneKey: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(UiShadow)
            .border(3.dp, UiGold)
            .padding(3.dp)
            .border(2.dp, Color.Black)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Fiery Orange-Yellow Artbook Backdrop (shifted hue subtly by chapter)
            val skyBrush = when (chapter) {
                1 -> Brush.verticalGradient(
                    listOf(Color(0xFF4A180B), Color(0xFFD15419), Color(0xFFFFA826), Color(0xFFFFE57F))
                )
                2 -> Brush.verticalGradient(
                    listOf(Color(0xFF281224), Color(0xFF8C2D19), Color(0xFFE86F20), Color(0xFFFFCC5C))
                )
                3 -> Brush.verticalGradient(
                    listOf(Color(0xFF260906), Color(0xFFB52B0F), Color(0xFFFF7B1A), Color(0xFFFFD84D))
                )
                else -> Brush.verticalGradient(
                    listOf(Color(0xFF1A0816), Color(0xFF6B141B), Color(0xFFD94A1E), Color(0xFFFFB640))
                )
            }
            drawRect(brush = skyBrush, size = size)

            // 2. Blazing Sun / Flame Halo behind the knight/mountains
            val sunCenter = Offset(w * 0.56f, h * 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF7C2), Color(0xFFFFAA2B).copy(alpha = 0.65f), Color.Transparent),
                    center = sunCenter,
                    radius = h * 0.58f
                ),
                radius = h * 0.58f,
                center = sunCenter
            )

            // Comic Flame Plumes
            drawFlameBands(w, h)

            // 3. Black Mountain Silhouettes (R4 background)
            drawBlackMountains(w, h, chapter)

            // 4. Chapter-Specific Landmarks + Ksatria Tengkorak Emas
            when {
                chapter == 1 && sceneKey == "ch1_dawn" -> {
                    drawVillageRoofsSilhouette(w, h)
                    drawKsatriaTengkorakEmas(w * 0.72f, h * 0.62f, scale = h * 0.0020f, silhouetteMode = true)
                }
                chapter == 2 -> {
                    drawCapitalTowersSilhouette(w, h)
                    drawKsatriaTengkorakEmas(w * 0.68f, h * 0.57f, scale = h * 0.0024f, silhouetteMode = false)
                }
                chapter == 3 -> {
                    // Full iconic R4 close-up focal portrait of Ksatria Tengkorak Emas
                    drawKsatriaTengkorakEmas(w * 0.52f, h * 0.55f, scale = h * 0.0033f, silhouetteMode = false)
                }
                chapter == 4 -> {
                    drawObsidianLightning(w, h)
                    drawKsatriaTengkorakEmas(w * 0.56f, h * 0.56f, scale = h * 0.0030f, silhouetteMode = false)
                }
                else -> {
                    drawKsatriaTengkorakEmas(w * 0.58f, h * 0.56f, scale = h * 0.0028f, silhouetteMode = false)
                }
            }

            // 5. Foreground Floating Embers & Bold Comic Ink Border
            val embers = listOf(
                0.12f to 0.76f, 0.24f to 0.42f, 0.36f to 0.82f,
                0.68f to 0.26f, 0.82f to 0.68f, 0.90f to 0.34f
            )
            embers.forEachIndexed { idx, (rx, ry) ->
                val r = if (idx % 2 == 0) 4.dp.toPx() else 2.5.dp.toPx()
                drawCircle(Color(0xFFFFEE88), radius = r, center = Offset(w * rx, h * ry))
                drawCircle(Color(0xFF220804), radius = r, center = Offset(w * rx, h * ry), style = Stroke(1.5.dp.toPx()))
            }

            // Bold comic frame lines inside canvas
            drawRect(
                color = Color(0xFF140905),
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawFlameBands(w: Float, h: Float) {
    val ink = Color(0xFF240B06)
    val flame = Path().apply {
        moveTo(0f, h * 0.75f)
        lineTo(w * 0.14f, h * 0.38f)
        lineTo(w * 0.28f, h * 0.62f)
        lineTo(w * 0.46f, h * 0.18f)
        lineTo(w * 0.62f, h * 0.48f)
        lineTo(w * 0.78f, h * 0.22f)
        lineTo(w * 0.92f, h * 0.54f)
        lineTo(w, h * 0.34f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(flame, Color(0xFFFF6E1A).copy(alpha = 0.42f))
    drawPath(flame, ink.copy(alpha = 0.25f), style = Stroke(width = 2.dp.toPx()))
}

private fun DrawScope.drawBlackMountains(w: Float, h: Float, chapter: Int) {
    val backMtn = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.72f)
        lineTo(w * 0.16f, h * 0.48f)
        lineTo(w * 0.33f, h * 0.68f)
        lineTo(w * 0.50f, h * 0.44f)
        lineTo(w * 0.70f, h * 0.66f)
        lineTo(w * 0.88f, h * 0.42f)
        lineTo(w, h * 0.62f)
        lineTo(w, h)
        close()
    }
    drawPath(backMtn, Color(0xFF1F110E))
    drawPath(backMtn, Color(0xFF0A0504), style = Stroke(width = 2.5.dp.toPx()))

    val frontMtn = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.82f)
        lineTo(w * 0.22f, h * 0.66f)
        lineTo(w * 0.44f, h * 0.80f)
        lineTo(w * 0.68f, h * 0.64f)
        lineTo(w, h * 0.78f)
        lineTo(w, h)
        close()
    }
    val fgCol = if (chapter == 4) Color(0xFF0B070B) else Color(0xFF0D0807)
    drawPath(frontMtn, fgCol)
    drawPath(frontMtn, Color.Black, style = Stroke(width = 3.dp.toPx()))
}

private fun DrawScope.drawVillageRoofsSilhouette(w: Float, h: Float) {
    val roofCol = Color(0xFF1A0F0B)
    for (i in 0..3) {
        val bx = w * (0.08f + i * 0.13f)
        val by = h * 0.78f
        drawRect(roofCol, Offset(bx, by), Size(w * 0.08f, h * 0.22f))
        val tri = Path().apply {
            moveTo(bx - 6f, by)
            lineTo(bx + w * 0.04f, by - h * 0.10f)
            lineTo(bx + w * 0.08f + 6f, by)
            close()
        }
        drawPath(tri, roofCol)
        drawRect(Color(0xFFFFCC44), Offset(bx + w * 0.025f, by + h * 0.04f), Size(w * 0.02f, h * 0.04f))
    }
}

private fun DrawScope.drawCapitalTowersSilhouette(w: Float, h: Float) {
    val towerCol = Color(0xFF160E14)
    val towers = listOf(0.10f to 0.24f, 0.24f to 0.16f, 0.36f to 0.28f)
    towers.forEach { (rx, topRatio) ->
        val tx = w * rx
        val tw = w * 0.07f
        val ty = h * topRatio
        drawRect(towerCol, Offset(tx, ty + h * 0.08f), Size(tw, h - ty))
        val spire = Path().apply {
            moveTo(tx - 4f, ty + h * 0.08f)
            lineTo(tx + tw * 0.5f, ty)
            lineTo(tx + tw + 4f, ty + h * 0.08f)
            close()
        }
        drawPath(spire, towerCol)
        drawPath(spire, Color.Black, style = Stroke(width = 2.dp.toPx()))
    }
}

private fun DrawScope.drawObsidianLightning(w: Float, h: Float) {
    val bolts = listOf(
        listOf(0.15f to 0.05f, 0.22f to 0.24f, 0.17f to 0.30f, 0.25f to 0.52f),
        listOf(0.84f to 0.04f, 0.78f to 0.22f, 0.85f to 0.28f, 0.76f to 0.50f)
    )
    bolts.forEach { pts ->
        val p = Path().apply {
            moveTo(w * pts[0].first, h * pts[0].second)
            pts.drop(1).forEach { (rx, ry) -> lineTo(w * rx, h * ry) }
        }
        drawPath(p, Color(0xFFFF4040), style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter))
        drawPath(p, Color(0xFFFFF2B0), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter))
    }
}

/**
 * Draws Ksatria Tengkorak Emas (Reference R4 Original Boss Art):
 * Gold-armored knight, beaked skull helm with glowing red eyes,
 * long crimson cape billowing behind, and huge crimson-white greatsword in left hand.
 */
private fun DrawScope.drawKsatriaTengkorakEmas(
    cx: Float,
    cy: Float,
    scale: Float,
    silhouetteMode: Boolean
) {
    val s = scale.coerceAtLeast(0.45f)
    val ink = Color(0xFF0E0604)
    val inkWidth = (2.6f * s).coerceIn(2f, 6f)

    val goldLight = if (silhouetteMode) Color(0xFF332018) else Color(0xFFFFE47A)
    val goldMid = if (silhouetteMode) Color(0xFF211410) else Color(0xFFD99B1E)
    val goldDark = if (silhouetteMode) Color(0xFF140B09) else Color(0xFF8C560D)
    val capeLight = if (silhouetteMode) Color(0xFF3D0C0E) else Color(0xFFE02B2B)
    val capeDark = if (silhouetteMode) Color(0xFF200608) else Color(0xFF7D0E14)
    val bladeCrimson = if (silhouetteMode) Color(0xFF421012) else Color(0xFFD62424)
    val bladeWhite = if (silhouetteMode) Color(0xFF705858) else Color(0xFFFDF5EE)

    // 1. Long Crimson Cape billowing behind
    val capePath = Path().apply {
        moveTo(cx - 26f * s, cy - 34f * s)
        lineTo(cx - 118f * s, cy + 72f * s)
        lineTo(cx - 72f * s, cy + 86f * s)
        lineTo(cx - 20f * s, cy + 92f * s)
        lineTo(cx + 88f * s, cy + 82f * s)
        lineTo(cx + 58f * s, cy - 30f * s)
        close()
    }
    drawPath(capePath, capeDark)
    drawPath(
        Path().apply {
            moveTo(cx - 24f * s, cy - 30f * s)
            lineTo(cx - 96f * s, cy + 62f * s)
            lineTo(cx - 18f * s, cy + 70f * s)
            lineTo(cx + 42f * s, cy - 28f * s)
            close()
        },
        capeLight
    )
    drawPath(capePath, ink, style = Stroke(width = inkWidth, join = StrokeJoin.Miter))

    // 2. Massive Crimson-White Greatsword held in Left Hand (viewer's right side)
    val swordBlade = Path().apply {
        moveTo(cx + 54f * s, cy + 20f * s)
        lineTo(cx + 128f * s, cy - 92f * s)
        lineTo(cx + 144f * s, cy - 104f * s)
        lineTo(cx + 142f * s, cy - 76f * s)
        lineTo(cx + 72f * s, cy + 32f * s)
        close()
    }
    val swordEdgeWhite = Path().apply {
        moveTo(cx + 62f * s, cy + 26f * s)
        lineTo(cx + 144f * s, cy - 104f * s)
        lineTo(cx + 142f * s, cy - 76f * s)
        lineTo(cx + 72f * s, cy + 32f * s)
        close()
    }
    drawPath(swordBlade, bladeCrimson)
    drawPath(swordEdgeWhite, bladeWhite)
    drawPath(swordBlade, ink, style = Stroke(width = inkWidth, join = StrokeJoin.Miter))

    // Crossguard on greatsword
    val guard = Path().apply {
        moveTo(cx + 42f * s, cy + 8f * s)
        lineTo(cx + 84f * s, cy + 36f * s)
        lineTo(cx + 78f * s, cy + 46f * s)
        lineTo(cx + 36f * s, cy + 18f * s)
        close()
    }
    drawPath(guard, goldMid)
    drawPath(guard, ink, style = Stroke(width = inkWidth))

    // 3. Golden Armored Torso & Tiered Shading
    val torso = Path().apply {
        moveTo(cx - 40f * s, cy - 34f * s)
        lineTo(cx + 40f * s, cy - 34f * s)
        lineTo(cx + 30f * s, cy + 48f * s)
        lineTo(cx - 30f * s, cy + 48f * s)
        close()
    }
    drawPath(torso, goldDark)
    drawPath(
        Path().apply {
            moveTo(cx - 36f * s, cy - 32f * s)
            lineTo(cx + 22f * s, cy - 32f * s)
            lineTo(cx + 14f * s, cy + 42f * s)
            lineTo(cx - 26f * s, cy + 42f * s)
            close()
        },
        goldMid
    )
    drawPath(
        Path().apply {
            moveTo(cx - 28f * s, cy - 28f * s)
            lineTo(cx + 6f * s, cy - 28f * s)
            lineTo(cx, cy + 16f * s)
            lineTo(cx - 20f * s, cy + 16f * s)
            close()
        },
        goldLight
    )
    drawPath(torso, ink, style = Stroke(width = inkWidth))

    // Crimson chest sash / crest
    drawRect(
        color = capeLight,
        topLeft = Offset(cx - 8f * s, cy - 22f * s),
        size = Size(16f * s, 56f * s)
    )
    drawRect(
        color = ink,
        topLeft = Offset(cx - 8f * s, cy - 22f * s),
        size = Size(16f * s, 56f * s),
        style = Stroke(width = inkWidth * 0.7f)
    )

    // 4. Spiked Gold Pauldrons (Shoulders)
    val leftPauldron = Path().apply {
        moveTo(cx - 72f * s, cy - 18f * s)
        lineTo(cx - 58f * s, cy - 52f * s)
        lineTo(cx - 22f * s, cy - 38f * s)
        lineTo(cx - 30f * s, cy - 6f * s)
        close()
    }
    val rightPauldron = Path().apply {
        moveTo(cx + 22f * s, cy - 38f * s)
        lineTo(cx + 58f * s, cy - 52f * s)
        lineTo(cx + 72f * s, cy - 18f * s)
        lineTo(cx + 30f * s, cy - 6f * s)
        close()
    }
    drawPath(leftPauldron, goldLight)
    drawPath(leftPauldron, ink, style = Stroke(width = inkWidth))
    drawPath(rightPauldron, goldMid)
    drawPath(rightPauldron, ink, style = Stroke(width = inkWidth))

    // 5. Left Arm gripping Greatsword Hilt
    drawLine(
        color = goldMid,
        start = Offset(cx + 42f * s, cy - 16f * s),
        end = Offset(cx + 62f * s, cy + 24f * s),
        strokeWidth = 14f * s,
        cap = StrokeCap.Square
    )
    drawLine(
        color = ink,
        start = Offset(cx + 42f * s, cy - 16f * s),
        end = Offset(cx + 62f * s, cy + 24f * s),
        strokeWidth = inkWidth
    )

    // 6. Beaked Gold Skull Helm + Glowing Crimson Eyes
    val helm = Path().apply {
        moveTo(cx - 22f * s, cy - 36f * s)
        lineTo(cx - 26f * s, cy - 72f * s)
        lineTo(cx, cy - 92f * s)
        lineTo(cx + 26f * s, cy - 72f * s)
        lineTo(cx + 22f * s, cy - 36f * s)
        // Sharp beaked face plate point at bottom center
        lineTo(cx, cy - 22f * s)
        close()
    }
    drawPath(helm, goldDark)
    drawPath(
        Path().apply {
            moveTo(cx - 20f * s, cy - 40f * s)
            lineTo(cx - 22f * s, cy - 70f * s)
            lineTo(cx, cy - 88f * s)
            lineTo(cx + 12f * s, cy - 68f * s)
            lineTo(cx, cy - 26f * s)
            close()
        },
        goldLight
    )
    // Crown horns on helm
    val leftHorn = Path().apply {
        moveTo(cx - 20f * s, cy - 74f * s)
        lineTo(cx - 42f * s, cy - 104f * s)
        lineTo(cx - 10f * s, cy - 82f * s)
        close()
    }
    val rightHorn = Path().apply {
        moveTo(cx + 20f * s, cy - 74f * s)
        lineTo(cx + 42f * s, cy - 104f * s)
        lineTo(cx + 10f * s, cy - 82f * s)
        close()
    }
    drawPath(leftHorn, goldMid); drawPath(leftHorn, ink, style = Stroke(width = inkWidth))
    drawPath(rightHorn, goldMid); drawPath(rightHorn, ink, style = Stroke(width = inkWidth))
    drawPath(helm, ink, style = Stroke(width = inkWidth, join = StrokeJoin.Miter))

    // Beak ridge line & Dark Visor Slit
    drawLine(ink, Offset(cx, cy - 84f * s), Offset(cx, cy - 24f * s), strokeWidth = inkWidth * 0.85f)
    drawRect(
        color = Color(0xFF1A0404),
        topLeft = Offset(cx - 16f * s, cy - 64f * s),
        size = Size(32f * s, 9f * s)
    )
    // Glowing Crimson Eyes
    drawRect(
        color = Color(0xFFFF2424),
        topLeft = Offset(cx - 13f * s, cy - 62f * s),
        size = Size(9f * s, 5f * s)
    )
    drawRect(
        color = Color(0xFFFF2424),
        topLeft = Offset(cx + 4f * s, cy - 62f * s),
        size = Size(9f * s, 5f * s)
    )
    drawCircle(Color(0xFFFFCCCC), radius = 1.8f * s, center = Offset(cx - 8f * s, cy - 60f * s))
    drawCircle(Color(0xFFFFCCCC), radius = 1.8f * s, center = Offset(cx + 8f * s, cy - 60f * s))
}
