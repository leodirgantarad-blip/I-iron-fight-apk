package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.AppLanguage
import com.example.model.StoryCatalog
import com.example.pixel.CutsceneR4Illustration
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.UiCream
import com.example.ui.theme.UiDarkBrown
import com.example.ui.theme.UiGold
import com.example.ui.theme.UiShadow
import com.example.ui.theme.UiWhite

/**
 * FASE 10: Chapter Narrative Scan / Cutscene Overlay.
 * - High-resolution R4 artbook illustration on top
 * - Narration text panel below with metallic-framed "Lanjut" button
 * - Skip button ("Lewati") in top-right corner
 */
@Composable
fun ChapterCutsceneOverlay(
    viewModel: GameViewModel,
    state: GameUiState
) {
    val chapter = state.activeCutsceneChapter ?: return
    val cutscene = StoryCatalog.chapterCutscenes[chapter] ?: return
    val slides = cutscene.slides
    if (slides.isEmpty()) return

    val slideIdx = state.cutsceneSlideIndex.coerceIn(0, slides.lastIndex)
    val slide = slides[slideIdx]
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    val isLastSlide = slideIdx + 1 >= slides.size

    BackHandler { viewModel.skipCutscene() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0705).copy(alpha = 0.94f))
            .clickable(enabled = false) {}
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("chapter_cutscene_overlay")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Bar: Chapter Header + Slide Index + Skip Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cutscene.title(lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = UiGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${cutscene.subtitle(lang)} • ${slideIdx + 1} / ${slides.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = UiCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                MetalFrameButton(
                    text = if (isId) "Lewati (Skip)" else "Skip",
                    isGoldAccent = false,
                    onClick = { viewModel.skipCutscene() },
                    testTagName = "cutscene_skip_btn"
                )
            }

            // Middle: High-Resolution R4 Comic Artbook Scene
            CutsceneR4Illustration(
                chapter = chapter,
                sceneKey = slide.sceneKey,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            // Bottom: Narrative Text Box + Metallic-Framed Lanjut Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp, max = 142.dp)
                    .background(UiDarkBrown)
                    .border(2.dp, UiGold)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = slide.speaker(lang).uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = UiGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = slide.narration(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            color = UiWhite
                        )
                    }

                    MetalFrameButton(
                        text = when {
                            !isLastSlide -> if (isId) "Lanjut" else "Next"
                            else -> if (isId) "Mulai Bab" else "Begin"
                        },
                        isGoldAccent = true,
                        showNextArrow = true,
                        onClick = { viewModel.advanceCutscene() },
                        testTagName = "cutscene_next_btn"
                    )
                }
            }
        }
    }
}

/**
 * Custom metallic riveted frame button for Chapter Cutscene navigation (FASE 10 Step 2).
 */
@Composable
private fun MetalFrameButton(
    text: String,
    isGoldAccent: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    showNextArrow: Boolean = false
) {
    val outerRim = if (isGoldAccent) Color(0xFFD9A93E) else Color(0xFF8B95A3)
    val midSteel = if (isGoldAccent) Color(0xFF7B5724) else Color(0xFF4B5461)
    val innerPlate = if (isGoldAccent) Color(0xFF3E2914) else Color(0xFF232830)
    val rivetCol = if (isGoldAccent) Color(0xFFFFE588) else Color(0xFFD0D8E2)

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .testTag(testTagName)
            .clickable(onClick = onClick)
            .drawBehind {
                drawRect(UiShadow)
                val p1 = 2.dp.toPx()
                drawRect(outerRim, Offset(p1, p1), Size(size.width - p1 * 2, size.height - p1 * 2))
                val p2 = 4.dp.toPx()
                drawRect(midSteel, Offset(p2, p2), Size(size.width - p2 * 2, size.height - p2 * 2))
                val p3 = 6.dp.toPx()
                drawRect(innerPlate, Offset(p3, p3), Size(size.width - p3 * 2, size.height - p3 * 2))
                // Top metallic shine highlight
                drawRect(rivetCol.copy(alpha = 0.45f), Offset(p3, p3), Size(size.width - p3 * 2, 2.dp.toPx()))
                // Four metallic corner rivets
                val rv = 3.5.dp.toPx()
                drawRect(rivetCol, Offset(p2, p2), Size(rv, rv))
                drawRect(rivetCol, Offset(size.width - p2 - rv, p2), Size(rv, rv))
                drawRect(rivetCol, Offset(p2, size.height - p2 - rv), Size(rv, rv))
                drawRect(rivetCol, Offset(size.width - p2 - rv, size.height - p2 - rv), Size(rv, rv))
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (isGoldAccent) UiGold else UiWhite,
                fontWeight = FontWeight.Bold
            )
            if (showNextArrow) {
                PixelSpriteView(
                    bitmap = PixelArtAtlas.getHudIcon("next_arrow"),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
