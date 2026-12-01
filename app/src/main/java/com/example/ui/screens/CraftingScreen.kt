package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun CraftingScreen(
    viewModel: GameViewModel,
    state: GameUiState,
    initialStation: CraftingStation = CraftingStation.BLACKSMITH,
    onClose: () -> Unit
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    var activeStation by remember { mutableStateOf(initialStation) }
    val stationRecipes = remember(activeStation) {
        GameCatalog.recipes.filter { it.station == activeStation }
    }
    var selectedRecipeId by remember(activeStation) { mutableStateOf(stationRecipes.firstOrNull()?.id) }
    val selectedRecipe = stationRecipes.firstOrNull { it.id == selectedRecipeId } ?: stationRecipes.first()
    val outputItem = GameCatalog.getItem(selectedRecipe.outputItemId)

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
                // Header + Station Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        CraftingStation.entries.forEach { st ->
                            PixelButton(
                                text = if (isId) st.labelId else st.labelEn,
                                selected = activeStation == st,
                                onClick = { activeStation = st }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${state.gold} G", style = MaterialTheme.typography.titleMedium, color = LightningLight)
                        PixelButton(if (isId) "Tutup" else "Close", icon = Icons.Filled.Close, danger = true, onClick = onClose)
                    }
                }

                // 3-Column Body (Art Bible 9.6)
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // LEFT: Scrollable Recipe List
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.6f))
                            .border(2.dp, UiMediumBrown)
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(stationRecipes) { recipe ->
                            val out = GameCatalog.getItem(recipe.outputItemId)
                            val isSel = recipe.id == selectedRecipe.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSel) UiMediumBrown else UiDarkBrown)
                                    .border(2.dp, if (isSel) UiGold else (out?.rarity?.color ?: UiMediumBrown))
                                    .clickable { selectedRecipeId = recipe.id }
                                    .padding(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (out != null) {
                                    PixelSpriteView(PixelArtAtlas.getItemIcon(out), out.name(lang), Modifier.size(30.dp))
                                    Column {
                                        Text("${out.name(lang)} x${recipe.outputCount}", style = MaterialTheme.typography.labelLarge, color = UiWhite)
                                        Text(if (isId) out.rarity.labelId else out.rarity.labelEn, style = MaterialTheme.typography.labelSmall, color = out.rarity.color)
                                    }
                                }
                            }
                        }
                    }

                    // CENTER: Preview + Ingredients
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.65f))
                            .border(2.dp, UiMediumBrown)
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (outputItem != null) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier.size(56.dp).background(UiDarkBrown).border(3.dp, outputItem.rarity.color),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PixelSpriteView(PixelArtAtlas.getItemIcon(outputItem), outputItem.name(lang), Modifier.size(44.dp))
                                }
                                Column {
                                    Text(outputItem.name(lang), style = MaterialTheme.typography.headlineMedium, color = outputItem.rarity.color)
                                    Text(outputItem.description(lang), style = MaterialTheme.typography.bodyMedium, color = UiCream)
                                }
                            }
                        }

                        Text(if (isId) "BAHAN DIPERLUKAN:" else "REQUIRED INGREDIENTS:", style = MaterialTheme.typography.labelLarge, color = UiGold)
                        selectedRecipe.ingredients.forEach { req ->
                            val ingItem = GameCatalog.getItem(req.itemId)
                            val owned = state.inventory.firstOrNull { it.itemId == req.itemId }?.quantity ?: 0
                            val enough = owned >= req.count
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(UiDarkBrown)
                                    .border(1.dp, if (enough) WindMid else UiBloodRed)
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (ingItem != null) {
                                        PixelSpriteView(PixelArtAtlas.getItemIcon(ingItem), ingItem.name(lang), Modifier.size(24.dp))
                                        Text(ingItem.name(lang), style = MaterialTheme.typography.bodyMedium, color = UiWhite)
                                    }
                                }
                                Text("$owned / ${req.count}", style = MaterialTheme.typography.labelLarge, color = if (enough) WindLight else FireLight)
                            }
                        }
                    }

                    // RIGHT: Quality Preview & Craft Button
                    val canCraft = state.gold >= selectedRecipe.goldCost && selectedRecipe.ingredients.all { req ->
                        (state.inventory.firstOrNull { it.itemId == req.itemId }?.quantity ?: 0) >= req.count
                    }
                    Column(
                        modifier = Modifier
                            .width(190.dp)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.65f))
                            .border(2.dp, UiGold)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(if (isId) "KUALITAS HASIL" else "OUTPUT PREVIEW", style = MaterialTheme.typography.labelLarge, color = UiGold)
                            if (outputItem != null) {
                                Text(
                                    text = if (isId) outputItem.rarity.labelId else outputItem.rarity.labelEn,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = outputItem.rarity.color
                                )
                            }
                            Text(
                                text = if (isId) "Biaya: ${selectedRecipe.goldCost} G" else "Cost: ${selectedRecipe.goldCost} G",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (state.gold >= selectedRecipe.goldCost) LightningLight else UiBloodRed
                            )
                        }

                        PixelButton(
                            text = if (isId) "TEMPA / BUAT" else "CRAFT ITEM",
                            icon = Icons.Filled.Build,
                            enabled = canCraft,
                            onClick = { viewModel.craftRecipe(selectedRecipe) },
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "craft_confirm_btn"
                        )
                    }
                }
            }
        }
    }
}
