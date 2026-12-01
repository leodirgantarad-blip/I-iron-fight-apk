package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.EconomyHelper
import com.example.model.GameCatalog
import com.example.model.ItemCategory
import com.example.model.NpcSpec
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.FireLight
import com.example.ui.theme.LightningLight
import com.example.ui.theme.UiCream
import com.example.ui.theme.UiDarkBrown
import com.example.ui.theme.UiGold
import com.example.ui.theme.UiMediumBrown
import com.example.ui.theme.UiShadow
import com.example.ui.theme.UiWhite
import com.example.ui.theme.WindLight

private enum class ShopTab { BUY, SELL }

@Composable
fun ShopModal(
    npc: NpcSpec,
    viewModel: GameViewModel,
    state: GameUiState,
    onClose: () -> Unit
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID

    var activeTab by remember(npc.id) { mutableStateOf(ShopTab.BUY) }
    var selectedBuyId by remember(npc.id) { mutableStateOf(npc.shopItemIds.firstOrNull()) }
    var selectedSellId by remember(npc.id) {
        mutableStateOf(state.inventory.firstOrNull()?.itemId)
    }
    var quantity by remember(npc.id, activeTab, selectedBuyId, selectedSellId) {
        mutableIntStateOf(1)
    }
    var feedbackMessage by remember(npc.id) { mutableStateOf<Pair<String, Boolean>?>(null) }

    // Keep selectedSellId synced with current inventory when items run out
    LaunchedEffect(state.inventory, activeTab) {
        if (activeTab == ShopTab.SELL) {
            val stillInBag = state.inventory.any { it.itemId == selectedSellId }
            if (!stillInBag) {
                selectedSellId = state.inventory.firstOrNull()?.itemId
                quantity = 1
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = false) {}
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = Modifier
                .fillMaxSize()
                .testTag("shop_modal"),
            contentPadding = PaddingValues(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header: Merchant + City | Buy / Sell Tabs | Live Gold in Top-Right + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${npc.name(lang)} — ${if (isId) "TOKO" else "SHOP"}",
                            style = MaterialTheme.typography.titleLarge,
                            color = UiGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = npc.zoneId.title(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = UiCream,
                            maxLines = 1
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelButton(
                            text = if (isId) "Beli" else "Buy",
                            icon = Icons.Filled.ShoppingCart,
                            selected = activeTab == ShopTab.BUY,
                            onClick = {
                                activeTab = ShopTab.BUY
                                quantity = 1
                                feedbackMessage = null
                            },
                            testTagName = "shop_tab_buy"
                        )
                        PixelButton(
                            text = if (isId) "Jual" else "Sell",
                            icon = Icons.Filled.Sell,
                            selected = activeTab == ShopTab.SELL,
                            onClick = {
                                activeTab = ShopTab.SELL
                                selectedSellId = state.inventory.firstOrNull()?.itemId
                                quantity = 1
                                feedbackMessage = null
                            },
                            testTagName = "shop_tab_sell"
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        // Live Gold Badge in Top Corner
                        Box(
                            modifier = Modifier
                                .background(UiShadow)
                                .border(2.dp, UiGold)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("shop_gold_display")
                        ) {
                            Text(
                                text = "${state.gold} G",
                                style = MaterialTheme.typography.titleMedium,
                                color = LightningLight,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        PixelButton(
                            text = if (isId) "Tutup" else "Close",
                            icon = Icons.Filled.Close,
                            danger = true,
                            onClick = onClose,
                            testTagName = "shop_close_btn"
                        )
                    }
                }

                // 2-Column Body: Item List (Left) | Quantity & Confirmation Panel (Right)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // LEFT COLUMN: List of Buyable or Sellable Items
                    LazyColumn(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.65f))
                            .border(2.dp, UiMediumBrown)
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (activeTab == ShopTab.BUY) {
                            items(npc.shopItemIds) { itemId ->
                                val item = GameCatalog.getItem(itemId) ?: return@items
                                val stock = state.remainingShopStock(npc.id, item.id)
                                val isSel = selectedBuyId == item.id
                                val canAffordOne = state.gold >= item.price && stock > 0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .background(if (isSel) UiMediumBrown else UiDarkBrown)
                                        .border(
                                            width = if (isSel) 2.dp else 1.dp,
                                            color = if (isSel) UiWhite else item.rarity.color
                                        )
                                        .clickable {
                                            selectedBuyId = item.id
                                            quantity = 1
                                            feedbackMessage = null
                                        }
                                        .padding(8.dp)
                                        .testTag("shop_buy_item_${item.id}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PixelSpriteView(
                                            PixelArtAtlas.getItemIcon(item),
                                            item.name(lang),
                                            Modifier.size(34.dp)
                                        )
                                        Column {
                                            Text(
                                                text = item.name(lang),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = item.rarity.color,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (stock > 0) {
                                                    if (isId) "Stok: $stock" else "Stock: $stock"
                                                } else {
                                                    if (isId) "Stok Habis" else "Sold Out"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (stock > 0) UiCream else FireLight
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${item.price} G",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (canAffordOne) LightningLight else FireLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            if (state.inventory.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isId) "Tas masih kosong." else "Your bag is empty.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = UiCream
                                        )
                                    }
                                }
                            } else {
                                items(state.inventory, key = { it.itemId }) { entry ->
                                    val item = GameCatalog.getItem(entry.itemId) ?: return@items
                                    val sellPrice = EconomyHelper.sellUnitPrice(item)
                                    val sellable = EconomyHelper.canSell(item)
                                    val isSel = selectedSellId == item.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .background(if (isSel) UiMediumBrown else UiDarkBrown)
                                            .border(
                                                width = if (isSel) 2.dp else 1.dp,
                                                color = if (isSel) UiWhite else item.rarity.color
                                            )
                                            .clickable {
                                                selectedSellId = item.id
                                                quantity = 1
                                                feedbackMessage = null
                                            }
                                            .padding(8.dp)
                                            .testTag("shop_sell_item_${item.id}"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            PixelSpriteView(
                                                PixelArtAtlas.getItemIcon(item),
                                                item.name(lang),
                                                Modifier.size(34.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "${item.name(lang)} x${entry.quantity}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = item.rarity.color,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (sellable) {
                                                        if (isId) item.category.labelId else item.category.labelEn
                                                    } else {
                                                        if (isId) "Item Quest • Tidak Bisa Dijual" else "Quest Item • Cannot Sell"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (sellable) UiCream else FireLight
                                                )
                                            }
                                        }

                                        Text(
                                            text = if (sellable) "+$sellPrice G" else if (isId) "Terkunci" else "Locked",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (sellable) WindLight else FireLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // RIGHT COLUMN: Selected Item Details, Quantity Picker, & Confirm Button
                    val activeItem = if (activeTab == ShopTab.BUY) {
                        selectedBuyId?.let { GameCatalog.getItem(it) }
                    } else {
                        selectedSellId?.let { GameCatalog.getItem(it) }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.72f))
                            .border(2.dp, activeItem?.rarity?.color ?: UiMediumBrown)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (activeItem != null) {
                            val ownedInBag = state.inventory
                                .filter { it.itemId == activeItem.id }
                                .sumOf { it.quantity }

                            if (activeTab == ShopTab.BUY) {
                                val stock = state.remainingShopStock(npc.id, activeItem.id)
                                val maxAffordable = if (activeItem.price > 0) (state.gold / activeItem.price) else 0
                                val maxQty = stock.coerceAtMost(maxAffordable).coerceAtLeast(1)
                                val safeQty = quantity.coerceIn(1, stock.coerceAtLeast(1))
                                val totalCost = activeItem.price * safeQty
                                val canConfirm = stock > 0 && safeQty <= stock && state.gold >= totalCost

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(UiDarkBrown)
                                                .border(2.dp, activeItem.rarity.color),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            PixelSpriteView(
                                                PixelArtAtlas.getItemIcon(activeItem),
                                                activeItem.name(lang),
                                                Modifier.size(36.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = activeItem.name(lang),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = activeItem.rarity.color,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${if (isId) activeItem.rarity.labelId else activeItem.rarity.labelEn} • ${if (isId) "Di Tas" else "In Bag"}: $ownedInBag",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = UiCream
                                            )
                                        }
                                    }

                                    Text(
                                        text = activeItem.description(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = UiWhite
                                    )

                                    Text(
                                        text = if (isId) "Harga Satuan: ${activeItem.price} G  |  Stok: $stock"
                                        else "Unit Price: ${activeItem.price} G  |  Stock: $stock",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = UiGold
                                    )

                                    QuantitySelectorRow(
                                        qty = safeQty,
                                        maxQty = stock.coerceAtLeast(1),
                                        maxFastQty = maxQty,
                                        isId = isId,
                                        onChange = { quantity = it }
                                    )

                                    Text(
                                        text = if (isId) "Total Bayar: $totalCost G" else "Total Cost: $totalCost G",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (state.gold >= totalCost) LightningLight else FireLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (state.gold < totalCost && stock > 0) {
                                        Text(
                                            text = if (isId) "Gold tidak mencukupi." else "Not enough Gold.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FireLight
                                        )
                                    }
                                    if (feedbackMessage != null) {
                                        val (msg, ok) = feedbackMessage!!
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ok) WindLight else FireLight
                                        )
                                    }
                                }

                                PixelButton(
                                    text = if (stock <= 0) {
                                        if (isId) "Stok Habis" else "Sold Out"
                                    } else {
                                        if (isId) "Konfirmasi Beli ($safeQty)" else "Confirm Buy ($safeQty)"
                                    },
                                    icon = Icons.Filled.Check,
                                    enabled = canConfirm,
                                    onClick = {
                                        val ok = viewModel.buyShopItem(npc.id, activeItem.id, safeQty)
                                        feedbackMessage = if (ok) {
                                            (if (isId) "Membeli ${safeQty}x ${activeItem.name(lang)} (-${activeItem.price * safeQty} G)"
                                            else "Bought ${safeQty}x ${activeItem.name(lang)} (-${activeItem.price * safeQty} G)") to true
                                        } else {
                                            (if (isId) "Transaksi gagal: Gold/Stok/Tas tidak cukup."
                                            else "Purchase failed: insufficient gold, stock, or bag space.") to false
                                        }
                                        quantity = 1
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTagName = "shop_confirm_buy"
                                )
                            } else {
                                val sellable = EconomyHelper.canSell(activeItem)
                                val unitSell = EconomyHelper.sellUnitPrice(activeItem)
                                val maxOwned = ownedInBag.coerceAtLeast(1)
                                val safeQty = quantity.coerceIn(1, maxOwned)
                                val totalEarn = unitSell * safeQty

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(UiDarkBrown)
                                                .border(2.dp, activeItem.rarity.color),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            PixelSpriteView(
                                                PixelArtAtlas.getItemIcon(activeItem),
                                                activeItem.name(lang),
                                                Modifier.size(36.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = activeItem.name(lang),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = activeItem.rarity.color,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${if (isId) activeItem.rarity.labelId else activeItem.rarity.labelEn} • ${if (isId) "Di Tas" else "In Bag"}: $ownedInBag",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = UiCream
                                            )
                                        }
                                    }

                                    Text(
                                        text = activeItem.description(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = UiWhite
                                    )

                                    if (!sellable || activeItem.category == ItemCategory.QUEST) {
                                        Text(
                                            text = if (isId) "Item Quest tidak dapat dijual ke toko."
                                            else "Quest items cannot be sold to merchants.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = FireLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    } else {
                                        Text(
                                            text = if (isId) "Harga Jual (50%): +$unitSell G / item"
                                            else "Sell Price (50%): +$unitSell G / each",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = WindLight
                                        )

                                        QuantitySelectorRow(
                                            qty = safeQty,
                                            maxQty = maxOwned,
                                            maxFastQty = maxOwned,
                                            isId = isId,
                                            onChange = { quantity = it }
                                        )

                                        Text(
                                            text = if (isId) "Total Diterima: +$totalEarn G" else "Total Earned: +$totalEarn G",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = LightningLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (feedbackMessage != null) {
                                        val (msg, ok) = feedbackMessage!!
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ok) WindLight else FireLight
                                        )
                                    }
                                }

                                PixelButton(
                                    text = if (!sellable) {
                                        if (isId) "Tidak Bisa Dijual" else "Cannot Sell"
                                    } else {
                                        if (isId) "Konfirmasi Jual ($safeQty)" else "Confirm Sell ($safeQty)"
                                    },
                                    icon = Icons.Filled.Check,
                                    enabled = sellable && ownedInBag >= safeQty,
                                    danger = sellable,
                                    onClick = {
                                        val ok = viewModel.sellInventoryItem(activeItem.id, safeQty)
                                        feedbackMessage = if (ok) {
                                            (if (isId) "Menjual ${safeQty}x ${activeItem.name(lang)} (+$totalEarn G)"
                                            else "Sold ${safeQty}x ${activeItem.name(lang)} (+$totalEarn G)") to true
                                        } else {
                                            (if (isId) "Gagal menjual item." else "Failed to sell item.") to false
                                        }
                                        quantity = 1
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTagName = "shop_confirm_sell"
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isId) "Pilih item untuk melihat detail." else "Select an item to view details.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = UiCream
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuantitySelectorRow(
    qty: Int,
    maxQty: Int,
    maxFastQty: Int,
    isId: Boolean,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { if (qty > 1) onChange(qty - 1) },
            enabled = qty > 1,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .background(UiDarkBrown)
                .border(1.dp, UiGold)
                .testTag("shop_qty_minus")
        ) {
            Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = if (isId) "Kurangi" else "Decrease",
                tint = UiGold
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .background(UiDarkBrown)
                .border(1.dp, UiMediumBrown),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${if (isId) "Jumlah" else "Qty"}: $qty",
                style = MaterialTheme.typography.labelLarge,
                color = UiWhite
            )
        }

        IconButton(
            onClick = { if (qty < maxQty) onChange(qty + 1) },
            enabled = qty < maxQty,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .background(UiDarkBrown)
                .border(1.dp, UiGold)
                .testTag("shop_qty_plus")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = if (isId) "Tambah" else "Increase",
                tint = UiGold
            )
        }

        PixelButton(
            text = "Max",
            onClick = { onChange(maxFastQty.coerceIn(1, maxQty)) },
            testTagName = "shop_qty_max"
        )
    }
}
