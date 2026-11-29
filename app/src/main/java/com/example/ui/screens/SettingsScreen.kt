package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.AppLanguage
import com.example.model.ControlMode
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
                        }
                        SettingsTab.GRAPHICS -> {
                            SettingsToggleRow(
                                label = if (isId) "Tampilkan Penghitung FPS" else "Show FPS Counter",
                                checked = s.showFps,
                                onToggle = { v -> viewModel.updateSettings { it.copy(showFps = v) } }
                            )
                            Text(
                                text = if (isId) "Rendering: Nearest-Neighbor 16-bit Pixel Grid Aktif"
                                else "Rendering: Nearest-Neighbor 16-bit Pixel Grid Active",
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
