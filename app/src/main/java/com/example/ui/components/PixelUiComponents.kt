package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.pixel.HudFrameStyle
import com.example.pixel.PixelArtAtlas
import com.example.ui.theme.UiCream
import com.example.ui.theme.UiDarkBrown
import com.example.ui.theme.UiGold
import com.example.ui.theme.UiMediumBrown
import com.example.ui.theme.UiShadow
import com.example.ui.theme.UiWhite

/**
 * 9-slice inspired classic RPG panel matching Art Bible 9.1:
 * Outer deep shadow (#1A0F05), border highlight (#C9A94A / #5C4030), inner brown (#3A2A1A).
 */
@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = UiDarkBrown,
    borderColor: Color = UiGold,
    innerBorderColor: Color = UiMediumBrown,
    contentPadding: PaddingValues = PaddingValues(10.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .drawBehind {
                // Deep outer shadow
                drawRect(color = UiShadow)
                // Gold / outer rim
                val p = 2.dp.toPx()
                drawRect(
                    color = borderColor,
                    topLeft = Offset(p, p),
                    size = Size(size.width - p * 2, size.height - p * 2)
                )
                // Medium brown bevel
                val p2 = 4.dp.toPx()
                drawRect(
                    color = innerBorderColor,
                    topLeft = Offset(p2, p2),
                    size = Size(size.width - p2 * 2, size.height - p2 * 2)
                )
                // Main panel surface
                val p3 = 6.dp.toPx()
                drawRect(
                    color = backgroundColor,
                    topLeft = Offset(p3, p3),
                    size = Size(size.width - p3 * 2, size.height - p3 * 2)
                )
                // Corner pixel rivets in gold
                val rivet = 4.dp.toPx()
                drawRect(borderColor, Offset(p2, p2), Size(rivet, rivet))
                drawRect(borderColor, Offset(size.width - p2 - rivet, p2), Size(rivet, rivet))
                drawRect(borderColor, Offset(p2, size.height - p2 - rivet), Size(rivet, rivet))
                drawRect(borderColor, Offset(size.width - p2 - rivet, size.height - p2 - rivet), Size(rivet, rivet))
            }
            .padding(6.dp)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    danger: Boolean = false,
    icon: ImageVector? = null,
    pixelIcon: ImageBitmap? = null,
    testTagName: String = "pixel_button_${text.lowercase().replace(" ", "_")}"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    // Art Bible 11.3: pressed scale 0.95 for 0.1s
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "btn_scale"
    )
    val bgColor = when {
        !enabled -> Color(0xFF282018)
        danger -> Color(0xFF6B2020)
        selected -> UiMediumBrown
        else -> UiDarkBrown
    }
    val borderCol = when {
        !enabled -> Color(0xFF5C4030)
        selected || isPressed -> UiWhite
        else -> UiGold
    }
    val textCol = when {
        !enabled -> Color(0xFF8C7A60)
        selected -> UiWhite
        else -> UiCream
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .scale(scale)
            .alpha(if (enabled) 1f else 0.72f)
            .testTag(testTagName)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .drawBehind {
                drawRect(UiShadow)
                val b = 2.dp.toPx()
                drawRect(borderCol, Offset(b, b), Size(size.width - b * 2, size.height - b * 2))
                val b2 = 4.dp.toPx()
                drawRect(bgColor, Offset(b2, b2), Size(size.width - b2 * 2, size.height - b2 * 2))
                // Metallic corner rivets & bevel highlight
                if (enabled) {
                    drawRect(
                        color = borderCol.copy(alpha = 0.35f),
                        topLeft = Offset(b2, b2),
                        size = Size(size.width - b2 * 2, 2.dp.toPx())
                    )
                    val rv = 3.dp.toPx()
                    drawRect(borderCol, Offset(b2 + 1f, b2 + 1f), Size(rv, rv))
                    drawRect(borderCol, Offset(size.width - b2 - rv - 1f, b2 + 1f), Size(rv, rv))
                }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (pixelIcon != null) {
                PixelSpriteView(
                    bitmap = pixelIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textCol,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = textCol,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Circular metallic/wooden RPG mobile button matching Reference R3 (no plain-text buttons, no emojis).
 */
@Composable
fun PixelRoundSpriteButton(
    iconBitmap: ImageBitmap,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    frameStyle: HudFrameStyle = HudFrameStyle.STEEL,
    tierColorArgb: Int? = null,
    size: Dp = 50.dp,
    iconSize: Dp = 26.dp,
    enabled: Boolean = true,
    testTagName: String? = null,
    overlayContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "round_btn_scale"
    )
    val frameBmp = remember(frameStyle, tierColorArgb) {
        PixelArtAtlas.getRoundFrame(frameStyle, tierColorArgb)
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .scale(scale)
            .alpha(if (enabled) 1f else 0.65f)
            .clip(CircleShape)
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        PixelSpriteView(
            bitmap = frameBmp,
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
        PixelSpriteView(
            bitmap = iconBitmap,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize)
        )
        if (overlayContent != null) {
            overlayContent()
        }
    }
}

/**
 * Nearest-neighbor pixel sprite renderer (FilterQuality.None — zero blur/AA).
 */
@Composable
fun PixelSpriteView(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    srcOffset: IntOffset = IntOffset.Zero,
    srcSize: IntSize = IntSize(bitmap.width, bitmap.height),
    flipHorizontal: Boolean = false
) {
    Canvas(modifier = modifier) {
        val dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
        if (flipHorizontal) {
            drawContext.canvas.save()
            drawContext.canvas.scale(-1f, 1f)
            drawContext.canvas.translate(-size.width, 0f)
            drawImage(
                image = bitmap,
                srcOffset = srcOffset,
                srcSize = srcSize,
                dstOffset = IntOffset.Zero,
                dstSize = dstSize,
                filterQuality = FilterQuality.None
            )
            drawContext.canvas.restore()
        } else {
            drawImage(
                image = bitmap,
                srcOffset = srcOffset,
                srcSize = srcSize,
                dstOffset = IntOffset.Zero,
                dstSize = dstSize,
                filterQuality = FilterQuality.None
            )
        }
    }
}

/**
 * Classic RPG dark-metal framed bar (HP / MP / STA / Boss) matching Reference R3.
 */
@Composable
fun PixelStatBar(
    label: String,
    current: Int,
    max: Int,
    fillColor: Color,
    highlightColor: Color,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val ratio = if (max <= 0) 0f else (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = UiWhite,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .background(Color(0xFF2B2830))
                .border(1.dp, Color(0xFF7D828C))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
        Box(
            modifier = Modifier
                .size(width, height)
                .drawBehind {
                    // Outer shadow & brushed dark steel bezel
                    drawRect(UiShadow)
                    val rim = 1.5.dp.toPx()
                    drawRect(Color(0xFF8C929E), Offset(rim, rim), Size(size.width - rim * 2, size.height - rim * 2))
                    val inner = 2.5.dp.toPx()
                    drawRect(Color(0xFF201C24), Offset(inner, inner), Size(size.width - inner * 2, size.height - inner * 2))
                }
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .heightIn(min = (height - 6.dp).coerceAtLeast(4.dp))
                    .background(fillColor)
                    .drawBehind {
                        drawRect(
                            color = highlightColor,
                            topLeft = Offset.Zero,
                            size = Size(size.width, (size.height * 0.34f).coerceAtLeast(2f))
                        )
                    }
            )
            Text(
                text = "$current/$max",
                style = MaterialTheme.typography.labelSmall,
                color = UiWhite,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = UiGold
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = UiCream.copy(alpha = 0.85f)
            )
        }
    }
}
