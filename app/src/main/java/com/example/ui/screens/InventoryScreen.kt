package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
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
fun InventoryScreen(
    viewModel: GameViewModel,
    state: GameUiState,
    onClose: () -> Unit
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    val stats = state.computeStats()
    var filterCat by remember { mutableStateOf<ItemCategory?>(null) }
    var selectedItemId by remember { mutableStateOf<String?>(state.inventory.firstOrNull()?.itemId) }

    val filteredEntries = remember(state.inventory, filterCat) {
        if (filterCat == null) state.inventory
        else state.inventory.filter { GameCatalog.getItem(it.itemId)?.category == filterCat }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Top Header: Title + Gold + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isId) "TAS & PERLENGKAPAN" else "INVENTORY & EQUIPMENT", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${state.gold} GOLD",
                            style = MaterialTheme.typography.titleMedium,
                            color = LightningLight,
                            modifier = Modifier.background(UiShadow).border(2.dp, UiGold).padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        PixelButton(
                            text = if (isId) "Tutup" else "Close",
                            icon = Icons.Filled.Close,
                            danger = true,
                            onClick = onClose,
                            testTagName = "inventory_close"
                        )
                    }
                }

                // Main 3-Column Body (Art Bible 9.4)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // LEFT: 7 Equipment Slots
                    Column(
                        modifier = Modifier
                            .width(120.dp)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.6f))
                            .border(2.dp, UiMediumBrown)
                            .padding(6.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(if (isId) "TERPASANG" else "EQUIPPED", style = MaterialTheme.typography.labelSmall, color = UiGold)
                        EquipSlot.entries.forEach { slot ->
                            val itemId = state.equipment.getSlot(slot)
                            val item = itemId?.let { GameCatalog.getItem(it) }
                            val borderCol = item?.rarity?.color ?: UiMediumBrown
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .background(UiDarkBrown)
                                    .border(2.dp, borderCol)
                                    .clickable(enabled = item != null) { selectedItemId = item?.id }
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (item != null) {
                                    PixelSpriteView(PixelArtAtlas.getItemIcon(item), item.name(lang), Modifier.size(28.dp))
                                    Text(item.name(lang), style = MaterialTheme.typography.labelSmall, color = UiWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                } else {
                                    Text(slot.name.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = Color.Gray, maxLines = 1)
                                }
                            }
                        }
                    }

                    // CENTER: Character Preview + Calculated Stats + Selected Tooltip
                    Column(
                        modifier = Modifier
                            .width(185.dp)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.65f))
                            .border(2.dp, UiMediumBrown)
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            val previewBmp = PixelArtAtlas.getPlayerSprite(
                                state.path, state.skin, state.hair, Direction.DOWN, PlayerAnimState.IDLE, 0, state.appearance
                            )
                            PixelSpriteView(previewBmp, "Hero Preview", Modifier.size(48.dp, 72.dp))
                            Text("${state.heroName} Lv.${state.level}", style = MaterialTheme.typography.labelLarge, color = UiGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("HP ${stats.maxHp}", style = MaterialTheme.typography.labelSmall, color = HpRedBright)
                                Text("MP ${stats.maxMp}", style = MaterialTheme.typography.labelSmall, color = MpBlueBright)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ATK ${stats.atk}", style = MaterialTheme.typography.labelSmall, color = FireLight)
                                Text("MAG ${stats.mag}", style = MaterialTheme.typography.labelSmall, color = WaterLight)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("DEF ${stats.def}", style = MaterialTheme.typography.labelSmall, color = EarthLight)
                                Text("SPD ${stats.spd}", style = MaterialTheme.typography.labelSmall, color = WindLight)
                            }
                        }

                        // Selected Item Tooltip & Action
                        val selItem = selectedItemId?.let { GameCatalog.getItem(it) }
                        if (selItem != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(UiDarkBrown)
                                    .border(2.dp, selItem.rarity.color)
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(selItem.name(lang), style = MaterialTheme.typography.labelLarge, color = selItem.rarity.color, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(selItem.description(lang), style = MaterialTheme.typography.labelSmall, color = UiCream, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                val inBag = state.inventory.any { it.itemId == selItem.id }
                                if (inBag) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (selItem.category != ItemCategory.MATERIAL && selItem.category != ItemCategory.QUEST) {
                                            PixelButton(
                                                text = if (selItem.category == ItemCategory.CONSUMABLE) (if (isId) "Pakai" else "Use") else (if (isId) "Pasang" else "Equip"),
                                                onClick = { viewModel.useInventoryItem(selItem.id) },
                                                modifier = Modifier.weight(1f).height(38.dp)
                                            )
                                        }
                                        if (EconomyHelper.canSell(selItem)) {
                                            PixelButton(
                                                text = "+${EconomyHelper.sellUnitPrice(selItem)}G",
                                                danger = true,
                                                onClick = { viewModel.sellInventoryItem(selItem.id) },
                                                modifier = Modifier.weight(0.8f).height(38.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // RIGHT: 8 x 5 = 40 Slot Grid + Bottom Controls
                    Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Category filter pills
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterPill(if (isId) "Semua" else "All", filterCat == null) { filterCat = null }
                            FilterPill(if (isId) "Senjata" else "Weapon", filterCat == ItemCategory.WEAPON) { filterCat = ItemCategory.WEAPON }
                            FilterPill(if (isId) "Zirah" else "Armor", filterCat == ItemCategory.ARMOR) { filterCat = ItemCategory.ARMOR }
                            FilterPill(if (isId) "Obat" else "Potion", filterCat == ItemCategory.CONSUMABLE) { filterCat = ItemCategory.CONSUMABLE }
                            FilterPill(if (isId) "Bahan" else "Mat", filterCat == ItemCategory.MATERIAL) { filterCat = ItemCategory.MATERIAL }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(8),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(UiShadow.copy(alpha = 0.5f))
                                .border(2.dp, UiMediumBrown)
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(40) { idx ->
                                val entry = filteredEntries.getOrNull(idx)
                                val item = entry?.let { GameCatalog.getItem(it.itemId) }
                                val isSelected = item != null && item.id == selectedItemId
                                val borderColor = when {
                                    isSelected -> UiGold
                                    item != null -> item.rarity.color
                                    else -> UiMediumBrown.copy(alpha = 0.5f)
                                }
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .background(if (item != null) UiDarkBrown else Color(0xFF22170D))
                                        .border(if (isSelected) 3.dp else 2.dp, borderColor)
                                        .clickable(enabled = item != null) { selectedItemId = item?.id },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (item != null && entry != null) {
                                        PixelSpriteView(PixelArtAtlas.getItemIcon(item), item.name(lang), Modifier.fillMaxSize(0.76f))
                                        if (entry.quantity > 1) {
                                            Text(
                                                text = "${entry.quantity}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = UiWhite,
                                                modifier = Modifier.align(Alignment.BottomEnd).background(UiShadow.copy(alpha = 0.8f)).padding(horizontal = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), modifier = Modifier.fillMaxWidth()) {
                            PixelButton(
                                text = if (isId) "Urutkan" else "Sort",
                                icon = Icons.Filled.Sort,
                                onClick = { viewModel.sortInventory() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) UiMediumBrown else UiShadow)
            .border(1.dp, if (selected) UiGold else UiMediumBrown)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) UiGold else UiCream)
    }
}
