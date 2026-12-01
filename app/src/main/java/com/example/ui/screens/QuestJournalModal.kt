package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.AppLanguage
import com.example.model.GameCatalog
import com.example.model.QuestData
import com.example.model.StoryCatalog
import com.example.model.StoryQuestHelper
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.*

/**
 * FASE 10: Chapter Quest Journal & Story Chronicle Modal.
 * Lists Main Quests & Side Quests per Chapter (1..4), displays choice-affected rewards,
 * and lets the player replay viewed Chapter Cutscenes.
 */
@Composable
fun QuestJournalModal(
    viewModel: GameViewModel,
    state: GameUiState,
    onClose: () -> Unit
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    val currentChapter = StoryQuestHelper.chapterForZone(state.currentZone)
    var selectedChapter by remember { mutableIntStateOf(currentChapter) }

    val chapterQuests = remember(selectedChapter) {
        GameCatalog.quests.filter { it.chapter == selectedChapter }
            .sortedByDescending { it.isMainQuest }
    }
    val cutscene = StoryCatalog.chapterCutscenes[selectedChapter]
    val canReplayCutscene = selectedChapter in state.viewedChapters || selectedChapter <= currentChapter

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp)
            .testTag("quest_journal_modal"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        PixelSpriteView(PixelArtAtlas.getHudIcon("quest"), null, Modifier.size(22.dp))
                        Text(
                            text = if (isId) "JURNAL MISI & CERITA" else "QUEST & STORY JOURNAL",
                            style = MaterialTheme.typography.headlineMedium,
                            color = UiGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    PixelButton(
                        text = if (isId) "Tutup" else "Close",
                        icon = Icons.Filled.Close,
                        danger = true,
                        onClick = onClose,
                        testTagName = "quest_journal_close"
                    )
                }

                // Chapter Tabs + Cutscene Replay Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (ch in 1..StoryQuestHelper.MAX_CHAPTER) {
                        PixelButton(
                            text = if (isId) "Bab $ch" else "Ch. $ch",
                            selected = selectedChapter == ch,
                            onClick = { selectedChapter = ch },
                            testTagName = "journal_tab_ch$ch"
                        )
                    }
                    if (cutscene != null && canReplayCutscene) {
                        PixelButton(
                            text = if (isId) "Putar Cutscene" else "Replay Cutscene",
                            icon = Icons.Filled.PlayArrow,
                            onClick = { viewModel.replayChapterCutscene(selectedChapter) },
                            testTagName = "journal_replay_cutscene"
                        )
                    }
                }

                // Saved Story Choice Summary Banner (if any relevant flags recorded)
                val activeFlagNotes = buildList {
                    when (state.storyFlags["ars_stance"]) {
                        "heroic" -> add(if (isId) "Sikap Ars: Janji Pahlawan" else "Ars Stance: Heroic Oath")
                        "mercenary" -> add(if (isId) "Sikap Ars: Kesepakatan Bayaran" else "Ars Stance: Mercenary Pact")
                    }
                    when (state.storyFlags["sharia_strategy"]) {
                        "stealth" -> add(if (isId) "Taktik Sharia: Pengintaian" else "Sharia Tactics: Recon")
                        "vanguard" -> add(if (isId) "Taktik Sharia: Garda Depan" else "Sharia Tactics: Vanguard")
                    }
                    when (state.storyFlags["korin_trust"]) {
                        "allied" -> add(if (isId) "Kuil Ratakia: Aliansi Korin" else "Ratakia: Allied with Korin")
                        "cautious" -> add(if (isId) "Kuil Ratakia: Waspada" else "Ratakia: Cautious")
                    }
                }
                if (activeFlagNotes.isNotEmpty()) {
                    Text(
                        text = (if (isId) "Pilihan Cerita Tersimpan: " else "Saved Story Choices: ") +
                            activeFlagNotes.joinToString("  |  "),
                        style = MaterialTheme.typography.labelSmall,
                        color = LightningLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(UiShadow)
                            .border(1.dp, UiGold.copy(alpha = 0.7f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Main & Side Quests List for Selected Chapter
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(UiShadow.copy(alpha = 0.6f))
                        .border(2.dp, UiMediumBrown)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chapterQuests, key = { it.id }) { q ->
                        QuestCardRow(q = q, state = state, lang = lang, isId = isId)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestCardRow(
    q: QuestData,
    state: GameUiState,
    lang: AppLanguage,
    isId: Boolean
) {
    val progress = state.quests[q.id]
    val reward = StoryQuestHelper.effectiveQuestRewards(q, state.storyFlags)
    val statusLabel = when {
        progress?.completed == true -> if (isId) "SELESAI" else "COMPLETED"
        progress != null && progress.accepted && progress.kills >= q.targetCount ->
            if (isId) "SIAP LAPOR" else "READY TO TURN IN"
        progress?.accepted == true ->
            "${progress.kills} / ${q.targetCount}"
        else -> if (isId) "BELUM DIAMBIL" else "AVAILABLE"
    }
    val statusColor = when {
        progress?.completed == true -> WindLight
        progress != null && progress.accepted && progress.kills >= q.targetCount -> LightningLight
        progress?.accepted == true -> UiGold
        else -> UiCream
    }
    val typeLabel = if (q.isMainQuest) {
        if (isId) "MISI UTAMA" else "MAIN QUEST"
    } else {
        if (isId) "MISI SAMPINGAN" else "SIDE QUEST"
    }
    val typeBg = if (q.isMainQuest) Color(0xFF6B2020) else Color(0xFF1F4B32)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(UiDarkBrown)
            .border(2.dp, if (q.isMainQuest) UiGold else WindMid)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = UiWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(typeBg)
                        .border(1.dp, if (q.isMainQuest) UiGold else WindLight)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(
                    text = q.title(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = UiGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelLarge,
                color = statusColor,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = q.desc(lang),
            style = MaterialTheme.typography.bodyMedium,
            color = UiWhite
        )

        val rewardItemName = reward.itemId?.let { GameCatalog.getItem(it)?.name(lang) }
        val bonusItemName = reward.bonusItemId?.let { GameCatalog.getItem(it)?.name(lang) }
        val rewardParts = buildList {
            add("${reward.gold} G")
            add("${reward.xp} XP")
            if (rewardItemName != null) add(rewardItemName)
            if (bonusItemName != null) add("+ $bonusItemName")
        }
        Text(
            text = (if (isId) "Hadiah: " else "Reward: ") + rewardParts.joinToString(" • "),
            style = MaterialTheme.typography.labelSmall,
            color = LightningLight
        )
        val bonusNote = reward.bonusNote(lang)
        if (bonusNote != null) {
            Text(
                text = (if (isId) "Efek Pilihan: " else "Choice Bonus: ") + bonusNote,
                style = MaterialTheme.typography.labelSmall,
                color = WindLight
            )
        }
    }
}
