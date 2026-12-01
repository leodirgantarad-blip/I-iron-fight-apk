package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.*
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.*

@Composable
fun NpcDialogueOverlay(
    viewModel: GameViewModel,
    state: GameUiState,
    onOpenCraftingStation: (CraftingStation) -> Unit
) {
    val npc = state.activeNpc ?: return
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    val tree = StoryCatalog.dialogueTrees[npc.id]
    val activeNode = remember(npc.id, state.currentDialogueNodeId) {
        state.currentDialogueNodeId?.let { tree?.nodes?.get(it) }
    }
    val pages = npc.dialogue(lang)
    val currentText = activeNode?.text(lang) ?: pages.getOrElse(state.dialoguePage) { pages.lastOrNull() ?: "" }
    var showShop by remember(npc.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp)
    ) {
        if (showShop && npc.shopItemIds.isNotEmpty()) {
            BackHandler { showShop = false }
            ShopModal(
                npc = npc,
                viewModel = viewModel,
                state = state,
                onClose = { showShop = false }
            )
        } else {
            val isDeren = npc.id.startsWith("deren")
            val hasChoices = activeNode?.choices?.isNotEmpty() == true
            val derenDests = remember(npc.id, state.currentZone) {
                if (isDeren) GameCatalog.getDerenDestinations(state.currentZone) else emptyList()
            }
            val raceBadgeColor = when (npc.race) {
                NpcRace.HUMAN -> UiCream
                NpcRace.ELF -> WindLight
                NpcRace.DEMON -> FireLight
                NpcRace.BEASTMAN -> LightningLight
            }
            PixelPanel(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .heightIn(
                        min = if (isDeren || hasChoices) 184.dp else 154.dp,
                        max = if (hasChoices) 272.dp else if (isDeren) 220.dp else 192.dp
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Name + Race Badge above Portrait
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(120.dp)
                    ) {
                        Text(
                            text = npc.name(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = UiGold,
                            maxLines = 1
                        )
                        val raceLabel = if (npc.id == "pendekar_tengkorak") {
                            if (isId) "Tengkorak" else "Undead"
                        } else npc.race.label(lang)
                        Text(
                            text = raceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = raceBadgeColor,
                            modifier = Modifier
                                .background(UiShadow)
                                .border(1.dp, raceBadgeColor.copy(alpha = 0.7f))
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(UiShadow)
                                .border(2.dp, UiGold),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = PixelArtAtlas.getNpcSprite(npc.id, 0, npc.race)
                            PixelSpriteView(bmp, npc.name(lang), Modifier.size(50.dp, 74.dp))
                        }
                    }

                    // Right: Scrollable Dialogue Text + Branching Choices / Deren Routes / Action Buttons
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = UiWhite
                            )

                            if (hasChoices && activeNode != null) {
                                activeNode.choices.forEach { choice ->
                                    val choiceText = if (choice.dungeonAction == EndlessDungeonHelper.ACTION_RESUME_FLOOR) {
                                        if (isId) {
                                            "Lanjutkan Dungeon (Lt.${state.currentDungeonFloor} • Rekor: ${state.highestDungeonFloor})"
                                        } else {
                                            "Resume Dungeon (Fl.${state.currentDungeonFloor} • Best: ${state.highestDungeonFloor})"
                                        }
                                    } else {
                                        choice.label(lang)
                                    }
                                    PixelButton(
                                        text = choiceText,
                                        pixelIcon = PixelArtAtlas.getHudIcon("next_arrow"),
                                        onClick = {
                                            viewModel.selectDialogueChoice(choice)
                                            if (choice.openShop && npc.shopItemIds.isNotEmpty()) {
                                                showShop = true
                                            } else if (choice.openCrafting && npc.station != null) {
                                                onOpenCraftingStation(npc.station)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTagName = "dialogue_choice_${choice.id}"
                                    )
                                }
                            }
                        }

                        if (isDeren && derenDests.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isId) "Berkuda Bersama Deren (5-9 dtk):" else "Ride with Deren (5-9s):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UiGold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    derenDests.forEach { dest ->
                                        PixelButton(
                                            text = "${dest.zoneId.title(lang)} (${dest.durationSec.toInt()}s)",
                                            pixelIcon = PixelArtAtlas.getHudIcon("horse_ride"),
                                            onClick = { viewModel.startDerenHorseTravel(dest) },
                                            modifier = Modifier.weight(1f),
                                            testTagName = "deren_dest_${dest.zoneId.id}"
                                        )
                                    }
                                }
                            }
                        }

                        if (!hasChoices) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                            ) {
                                if (npc.shopItemIds.isNotEmpty()) {
                                    PixelButton(
                                        text = if (isId) "Toko" else "Shop",
                                        icon = Icons.Filled.ShoppingCart,
                                        onClick = { showShop = true },
                                        testTagName = "dialogue_shop_btn"
                                    )
                                }
                                if (npc.station != null) {
                                    PixelButton(
                                        text = if (isId) "Tempa / Racik" else "Craft",
                                        icon = Icons.Filled.Build,
                                        onClick = { onOpenCraftingStation(npc.station) }
                                    )
                                }
                                val isLast = activeNode != null || state.dialoguePage + 1 >= pages.size
                                val nextLabel = when {
                                    !isLast -> if (isId) "Lanjut" else "Next"
                                    npc.questId != null && state.quests[npc.questId] == null ->
                                        if (isId) "Terima Misi" else "Accept Quest"
                                    else -> if (isId) "Selesai" else "Close"
                                }
                                PixelButton(
                                    text = nextLabel,
                                    pixelIcon = if (!isLast) PixelArtAtlas.getHudIcon("next_arrow") else null,
                                    onClick = { viewModel.advanceDialogue() },
                                    testTagName = "dialogue_next_btn"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
