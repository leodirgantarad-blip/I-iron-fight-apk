package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.AppLanguage
import com.example.model.AppScreen
import com.example.model.ControlMode
import com.example.model.EffectQuality
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.theme.*

private enum class SettingsTab(val labelEn: String, val labelId: String) {
    AUDIO("Audio", "Audio"),
    CONTROL("Control", "Kontrol"),
    GRAPHICS("Graphics", "Grafis"),
    LANGUAGE("Language", "Bahasa")
}

@Composable
fun SettingsScreen(
    viewModel: GameViewModel,
    state: GameUiState,
    onClose: () -> Unit
) {
    val s = state.settings
    val isId = s.language == AppLanguage.ID
    var activeTab by remember { mutableStateOf(SettingsTab.AUDIO) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth(0.92f).fillMaxHeight(0.88f)) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isId) "PENGATURAN" else "SETTINGS", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                    PixelButton(if (isId) "Tutup" else "Close", icon = Icons.Filled.Close, danger = true, onClick = onClose)
                }

                // 4 Tabs (Art Bible 9.7)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SettingsTab.entries.forEach { tab ->
                        PixelButton(
                            text = if (isId) tab.labelId else tab.labelEn,
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(UiShadow.copy(alpha = 0.65f))
                        .border(2.dp, UiMediumBrown)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (activeTab) {
                        SettingsTab.AUDIO -> {
                            Text("BGM Volume: ${s.bgmVolume}%", style = MaterialTheme.typography.titleMedium, color = UiCream)
                            Slider(
                                value = s.bgmVolume.toFloat(),
                                onValueChange = { v -> viewModel.updateSettings { it.copy(bgmVolume = v.toInt()) } },
                                valueRange = 0f..100f
                            )
                            Text("SFX Volume: ${s.sfxVolume}%", style = MaterialTheme.typography.titleMedium, color = UiCream)
                            Slider(
                                value = s.sfxVolume.toFloat(),
                                onValueChange = { v -> viewModel.updateSettings { it.copy(sfxVolume = v.toInt()) } },
                                valueRange = 0f..100f
                            )
                        }
                        SettingsTab.CONTROL -> {
                            SettingsToggleRow(
                                label = if (isId) "Serangan Otomatis (Auto-Attack)" else "Auto-Attack Nearby Foes",
                                checked = s.autoAttack,
                                onToggle = { v -> viewModel.updateSettings { it.copy(autoAttack = v) } }
                            )
                            SettingsToggleRow(
                                label = if (isId) "Getaran Haptik (Vibration)" else "Combat Vibration",
                                checked = s.vibration,
                                onToggle = { v -> viewModel.updateSettings { it.copy(vibration = v) } }
                            )
                            Text(if (isId) "Mode Gerakan:" else "Movement Control:", style = MaterialTheme.typography.titleMedium, color = UiGold)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PixelButton(
                                    text = "Joystick",
                                    selected = s.controlMode == ControlMode.JOYSTICK,
                                    onClick = { viewModel.updateSettings { it.copy(controlMode = ControlMode.JOYSTICK) } },
                                    modifier = Modifier.weight(1f)
                                )
                                PixelButton(
                                    text = "Tap-to-Move",
                                    selected = s.controlMode == ControlMode.TAP_TO_MOVE,
                                    onClick = { viewModel.updateSettings { it.copy(controlMode = ControlMode.TAP_TO_MOVE) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(color = UiMediumBrown)
                            Text(
                                text = if (isId) "Tata Letak HUD (${s.hudOffsets.size} diubah):" else "HUD Layout (${s.hudOffsets.size} moved):",
                                style = MaterialTheme.typography.titleMedium,
                                color = UiGold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                if (state.screen == AppScreen.GAME) {
                                    PixelButton(
                                        text = if (isId) "Atur Posisi HUD" else "Edit HUD Layout",
                                        icon = Icons.Filled.OpenWith,
                                        onClick = {
                                            onClose()
                                            viewModel.setEditHudMode(true)
                                        },
                                        modifier = Modifier.weight(1f),
                                        testTagName = "settings_edit_hud"
                                    )
                                }
                                PixelButton(
                                    text = if (isId) "Reset Posisi" else "Reset Position",
                                    icon = Icons.Filled.RestartAlt,
                                    danger = s.hudOffsets.isNotEmpty(),
                                    onClick = { viewModel.resetHudLayout() },
                                    modifier = Modifier.weight(1f),
                                    testTagName = "settings_reset_hud"
                                )
                            }

                            Text(
                                text = if (isId)
                                    "Input Eksternal Aktif: Mouse (Klik Kiri Serang/Jalan, Kanan Dodge), Keyboard (WASD/Panah, Spasi Serang, Shift Dodge, 1-4 Skill, E Interaksi, Esc Pause), Controller/Gamepad (Stik Kiri, A Serang, B Dodge, Bumper Skill)."
                                else
                                    "External Inputs Active: Mouse (Left Attack/Walk, Right Dodge), Keyboard (WASD/Arrows, Space Attack, Shift Dodge, 1-4 Skills, E Interact, Esc Pause), Controller (Left Stick, A Attack, B Dodge, Bumpers Skills).",
                                style = MaterialTheme.typography.labelSmall,
                                color = UiCream.copy(alpha = 0.85f)
                            )
                        }
                        SettingsTab.GRAPHICS -> {
                            SettingsToggleRow(
                                label = if (isId) "Tampilkan Penghitung FPS" else "Show FPS Counter",
                                checked = s.showFps,
                                onToggle = { v -> viewModel.updateSettings { it.copy(showFps = v) } }
                            )
                            Text(
                                text = if (isId) "Kualitas Efek (Partikel, Animasi, Guncangan):" else "Effect Quality (Particles, Animations, Screen FX):",
                                style = MaterialTheme.typography.titleMedium,
                                color = UiGold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                EffectQuality.entries.forEach { quality ->
                                    val label = when (quality) {
                                        EffectQuality.VERY_HIGH -> "Very High"
                                        EffectQuality.HIGH -> "High"
                                        EffectQuality.MEDIUM -> "Medium"
                                        EffectQuality.LOW -> "Low"
                                    }
                                    PixelButton(
                                        text = label,
                                        selected = s.effectQuality == quality,
                                        onClick = { viewModel.updateSettings { it.copy(effectQuality = quality) } },
                                        modifier = Modifier.weight(1f),
                                        testTagName = "settings_effect_${quality.name.lowercase()}"
                                    )
                                }
                            }
                            Text(
                                text = when (s.effectQuality) {
                                    EffectQuality.VERY_HIGH -> if (isId) "Very High: Partikel terpadat (30), animasi air lebih halus, guncangan layar penuh." else "Very High: Densest particles (30), smoother water animation, full screen shake."
                                    EffectQuality.HIGH -> if (isId) "High: Partikel penuh (20), animasi air/obor aktif, guncangan layar penuh." else "High: Full particles (20), animated water/torches, full screen shake."
                                    EffectQuality.MEDIUM -> if (isId) "Medium: Partikel sedang (8), animasi aktif, guncangan ringan." else "Medium: Balanced particles (8), animated tiles, light screen shake."
                                    EffectQuality.LOW -> if (isId) "Low: Tanpa partikel latar & guncangan, optimal untuk FPS stabil." else "Low: Ambient particles & screen shake disabled for maximum FPS."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = WindLight
                            )
                        }
                        SettingsTab.LANGUAGE -> {
                            Text(if (isId) "Pilih Bahasa:" else "Select Language:", style = MaterialTheme.typography.titleMedium, color = UiGold)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AppLanguage.entries.forEach { langOpt ->
                                    PixelButton(
                                        text = langOpt.label,
                                        selected = s.language == langOpt,
                                        onClick = { viewModel.updateSettings { it.copy(language = langOpt) } },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = UiCream)
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}
