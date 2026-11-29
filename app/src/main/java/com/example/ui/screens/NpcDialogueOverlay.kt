package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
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
    val pages = npc.dialogue(lang)
    val currentText = pages.getOrElse(state.dialoguePage) { pages.lastOrNull() ?: "" }
    var showShop by remember(npc.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp)
    ) {
        if (showShop && npc.shopItemIds.isNotEmpty()) {
            PixelPanel(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.85f)
                    .fillMaxHeight(0.82f)
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${npc.name(lang)} — ${if (isId) "TOKO" else "SHOP"}", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${state.gold} G", style = MaterialTheme.typography.titleMedium, color = LightningLight)
                            PixelButton(if (isId) "Tutup" else "Back", icon = Icons.Filled.Close, danger = true, onClick = { showShop = false })
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(npc.shopItemIds) { itemId ->
                            val item = GameCatalog.getItem(itemId) ?: return@items
                            val canAfford = state.gold >= item.price
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(UiShadow.copy(alpha = 0.7f))
                                    .border(2.dp, item.rarity.color)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PixelSpriteView(PixelArtAtlas.getItemIcon(item), item.name(lang), Modifier.size(34.dp))
                                    Column {
                                        Text(item.name(lang), style = MaterialTheme.typography.titleMedium, color = item.rarity.color)
                                        Text(item.description(lang), style = MaterialTheme.typography.bodyMedium, color = UiCream)
                                    }
                                }
                                PixelButton(
                                    text = "${item.price} G",
                                    enabled = canAfford,
                                    onClick = { viewModel.buyShopItem(item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom ~34% Dialogue Panel (Art Bible 9.8)
        PixelPanel(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(min = 148.dp, max = 185.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Name above Portrait (128px style frame)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(116.dp)
                ) {
                    Text(
                        text = npc.name(lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = UiGold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(UiShadow)
                            .border(2.dp, UiGold),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = PixelArtAtlas.getNpcSprite(npc.id, 0)
                        PixelSpriteView(bmp, npc.name(lang), Modifier.size(52.dp, 78.dp))
                    }
                }

                // Right: Scrollable Dialogue Text + Shop/Craft/Next Buttons
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = UiWhite,
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                    ) {
                        if (npc.shopItemIds.isNotEmpty()) {
                            PixelButton(
                                text = if (isId) "Toko" else "Shop",
                                icon = Icons.Filled.ShoppingCart,
                                onClick = { showShop = true }
                            )
                        }
                        if (npc.station != null) {
                            PixelButton(
                                text = if (isId) "Tempa / Racik" else "Craft",
                                icon = Icons.Filled.Build,
                                onClick = { onOpenCraftingStation(npc.station) }
                            )
                        }
                        val isLast = state.dialoguePage + 1 >= pages.size
                        val nextLabel = when {
                            !isLast -> if (isId) "Lanjut ▶" else "Next ▶"
                            npc.questId != null && state.quests[npc.questId] == null -> if (isId) "Terima Misi" else "Accept Quest"
                            else -> if (isId) "Selesai" else "Close"
                        }
                        PixelButton(
                            text = nextLabel,
                            onClick = { viewModel.advanceDialogue() },
                            testTagName = "dialogue_next_btn"
                        )
                    }
                }
            }
        }
    }
}
