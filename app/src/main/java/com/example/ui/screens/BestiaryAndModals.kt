package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.*
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun PauseModal(
    viewModel: GameViewModel,
    state: GameUiState
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.width(420.dp)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (isId) "JEDA PERMAINAN" else "GAME PAUSED", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                Text("${state.currentZone.title(lang)} • Lv.${state.level}", style = MaterialTheme.typography.bodyMedium, color = UiCream)

                // World Map Fast Travel Row (explore all 6 Art Bible zones anytime!)
                Text(if (isId) "Perjalanan Cepat Zona:" else "Quick Zone Travel:", style = MaterialTheme.typography.labelSmall, color = UiGold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(ZoneId.ARS, ZoneId.SHARIA, ZoneId.RATAKIA).forEach { z ->
                        PixelButton(z.name, selected = state.currentZone == z, onClick = { viewModel.travelToZone(z) }, modifier = Modifier.weight(1f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(ZoneId.RAPAN, ZoneId.RIKARISU, ZoneId.ROA).forEach { z ->
                        PixelButton(z.name, selected = state.currentZone == z, onClick = { viewModel.travelToZone(z) }, modifier = Modifier.weight(1f))
                    }
                }

                PixelButton(if (isId) "Lanjutkan" else "Resume", icon = Icons.Filled.PlayArrow, onClick = { viewModel.closeModal() }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PixelButton(if (isId) "Bestiarium" else "Bestiary", icon = Icons.Filled.MenuBook, onClick = { viewModel.openModal(ActiveModal.BESTIARY) }, modifier = Modifier.weight(1f))
                    PixelButton(if (isId) "Pengaturan" else "Settings", icon = Icons.Filled.Settings, onClick = { viewModel.openModal(ActiveModal.SETTINGS) }, modifier = Modifier.weight(1f))
                }
                PixelButton(
                    text = if (isId) "Simpan & Menu Utama" else "Save & Main Menu",
                    danger = true,
                    onClick = { viewModel.returnToMainMenu() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun GameOverModal(viewModel: GameViewModel, state: GameUiState) {
    val isId = state.settings.language == AppLanguage.ID
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.width(380.dp), borderColor = UiBloodRed) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (isId) "PAHLAWAN TUMBANG" else "YOU HAVE FALLEN", style = MaterialTheme.typography.displaySmall, color = FireLight)
                Text(
                    text = if (isId) "Pulihkan kekuatanmu kembali di Desa Ars." else "Recover your strength back at Ars Village.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UiCream
                )
                PixelButton(
                    text = if (isId) "Bangkit di Desa Ars" else "Revive at Ars Village",
                    onClick = { viewModel.respawnAtArs() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun ChatModal(viewModel: GameViewModel, state: GameUiState) {
    val isId = state.settings.language == AppLanguage.ID
    val messages by viewModel.lan.chatMessages.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.65f)).windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.width(480.dp).fillMaxHeight(0.8f)) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isId) "OBROLAN LAN CO-OP" else "LAN CO-OP CHAT", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                    PixelButton(if (isId) "Tutup" else "Close", danger = true, onClick = { viewModel.closeModal() })
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().background(UiShadow).border(1.dp, UiMediumBrown).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (messages.isEmpty()) {
                        item {
                            Text(
                                text = if (isId) "Belum ada pesan. Gunakan Host/Join LAN di Menu Utama untuk bermain bersama!"
                                else "No messages yet. Host or Join LAN from Main Menu to play co-op!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = UiCream.copy(alpha = 0.7f)
                            )
                        }
                    }
                    items(messages) { m ->
                        Text(
                            text = "[${m.sender}] ${m.text}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (m.isSystem) UiGold else UiWhite
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text(if (isId) "Ketik pesan..." else "Type message...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    PixelButton(if (isId) "Kirim" else "Send", onClick = {
                        viewModel.lan.sendChat(state.heroName, input)
                        input = ""
                    })
                }
            }
        }
    }
}

@Composable
fun BestiaryScreen(
    state: GameUiState,
    onClose: () -> Unit
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    var selectedMonster by remember { mutableStateOf(GameCatalog.monsters.first()) }
    var bossPhasePreview by remember { mutableIntStateOf(1) }
    var animFrame by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(200L)
            animFrame = (animFrame + 1) % 4
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isId) "BESTIARIUM MONSTER & BOS (16 ENTITAS)" else "MONSTER & BOSS BESTIARY (16)", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                    PixelButton(if (isId) "Tutup" else "Close", icon = Icons.Filled.Close, danger = true, onClick = onClose)
                }

                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight().background(UiShadow.copy(alpha = 0.65f)).border(2.dp, UiMediumBrown).padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(GameCatalog.monsters) { m ->
                            val isSel = m.id == selectedMonster.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSel) UiMediumBrown else UiDarkBrown)
                                    .border(2.dp, if (isSel) UiGold else m.rank.color)
                                    .clickable {
                                        selectedMonster = m
                                        bossPhasePreview = 1
                                    }
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(m.name(lang), style = MaterialTheme.typography.titleMedium, color = UiWhite)
                                Text(
                                    text = "RANK ${m.rank.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = m.rank.color
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1.25f).fillMaxHeight().background(UiShadow.copy(alpha = 0.7f)).border(2.dp, selectedMonster.rank.color).padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(selectedMonster.name(lang), style = MaterialTheme.typography.headlineMedium, color = UiGold)
                            Text(
                                text = "Rank ${selectedMonster.rank.label} • ${selectedMonster.widthPx}x${selectedMonster.heightPx}px • ${selectedMonster.element.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = selectedMonster.rank.color
                            )
                        }

                        val bmp = PixelArtAtlas.getMonsterSprite(selectedMonster.id, animFrame, bossPhasePreview)
                        PixelSpriteView(bmp, selectedMonster.name(lang), Modifier.size(135.dp))

                        if (selectedMonster.isBoss) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (ph in 1..3) {
                                    PixelButton("Phase $ph", selected = bossPhasePreview == ph, onClick = { bossPhasePreview = ph })
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isId) selectedMonster.loreId else selectedMonster.loreEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = UiCream
                            )
                            Text(
                                text = "HP ${selectedMonster.maxHp}  •  ATK ${selectedMonster.atk}  •  EXP ${selectedMonster.xpReward}  •  ${selectedMonster.goldReward}G",
                                style = MaterialTheme.typography.labelLarge,
                                color = LightningLight
                            )
                        }
                    }
                }
            }
        }
    }
}
