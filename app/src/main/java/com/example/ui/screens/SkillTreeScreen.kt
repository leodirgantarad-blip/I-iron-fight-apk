package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.AppLanguage
import com.example.model.GameCatalog
import com.example.pixel.HudFrameStyle
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelRoundSpriteButton
import com.example.ui.theme.*

@Composable
fun SkillTreeScreen(
    viewModel: GameViewModel,
    state: GameUiState,
    onClose: () -> Unit
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    var selectedSkillId by remember { mutableStateOf(GameCatalog.skills.first().id) }
    val selectedNode = GameCatalog.skillMap[selectedSkillId] ?: GameCatalog.skills.first()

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isId) "POHON SKILL (6x4)" else "SKILL TREE (6x4)", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                    val roleStarterNode = GameCatalog.roleStarterSkills.firstOrNull { it.id in state.unlockedSkills }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (roleStarterNode != null) {
                            PixelButton(
                                text = roleStarterNode.name(lang),
                                selected = selectedSkillId == roleStarterNode.id,
                                pixelIcon = PixelArtAtlas.getSkillIcon(roleStarterNode.id, roleStarterNode.element, roleStarterNode.tier),
                                onClick = { selectedSkillId = roleStarterNode.id },
                                testTagName = "skill_node_${roleStarterNode.id}"
                            )
                        }
                        Text(
                            text = if (isId) "Poin Skill: ${state.skillPoints}" else "Skill Points: ${state.skillPoints}",
                            style = MaterialTheme.typography.titleMedium,
                            color = LightningLight,
                            modifier = Modifier.background(UiShadow).border(2.dp, UiGold).padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        PixelButton(
                            text = if (isId) "Tutup" else "Close",
                            icon = Icons.Filled.Close,
                            danger = true,
                            onClick = onClose,
                            testTagName = "skill_tree_close"
                        )
                    }
                }

                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // 6 x 4 Grid with connection lines (Art Bible 9.5)
                    Box(
                        modifier = Modifier
                            .weight(1.45f)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.65f))
                            .border(2.dp, UiMediumBrown)
                            .padding(10.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cellW = size.width / 6f
                            val cellH = size.height / 4f
                            for (row in 0..3) {
                                val y = row * cellH + cellH / 2f
                                drawLine(
                                    color = UiGold.copy(alpha = 0.55f),
                                    start = Offset(cellW / 2f, y),
                                    end = Offset(size.width - cellW / 2f, y),
                                    strokeWidth = 4.dp.toPx()
                                )
                            }
                        }

                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                            for (row in 0..3) {
                                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                    for (col in 0..5) {
                                        val node = GameCatalog.skills.first { it.row == row && it.col == col }
                                        val isUnlocked = node.id in state.unlockedSkills
                                        val prereqsMet = node.prereqIds.all { it in state.unlockedSkills }
                                        val isSelected = node.id == selectedSkillId
                                        val tierArgb = if (isUnlocked) PixelArtAtlas.skillTierFrameArgb(node.tier) else null
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .then(
                                                    if (isSelected) Modifier.border(2.dp, UiWhite, CircleShape)
                                                    else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            PixelRoundSpriteButton(
                                                iconBitmap = PixelArtAtlas.getSkillIcon(node.id, node.element, node.tier),
                                                contentDescription = node.name(lang),
                                                frameStyle = if (isUnlocked) HudFrameStyle.STEEL else HudFrameStyle.BRONZE,
                                                tierColorArgb = tierArgb,
                                                size = 52.dp,
                                                iconSize = 28.dp,
                                                testTagName = "skill_node_${node.id}",
                                                modifier = Modifier.alpha(if (isUnlocked || prereqsMet) 1f else 0.52f),
                                                onClick = { selectedSkillId = node.id }
                                            ) {
                                                if (!isUnlocked) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Lock,
                                                        contentDescription = "Locked",
                                                        tint = if (prereqsMet) UiGold else Color(0xFF999999),
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .size(15.dp)
                                                            .background(UiShadow, CircleShape)
                                                            .padding(2.dp)
                                                    )
                                                } else if (!node.isPassive && node.id in state.equippedSkills) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Star,
                                                        contentDescription = "Equipped",
                                                        tint = UiGold,
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .size(15.dp)
                                                            .background(UiShadow, CircleShape)
                                                            .padding(1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Right Skill Inspector + Unlock + Assign to 4 HUD Slots
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(UiShadow.copy(alpha = 0.7f))
                            .border(2.dp, selectedNode.tier.color)
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(selectedNode.name(lang), style = MaterialTheme.typography.headlineMedium, color = selectedNode.tier.color)
                            Text(
                                text = "${selectedNode.tier.labelEn} • ${if (selectedNode.isPassive) "PASSIVE" else "${selectedNode.mpCost} MP / ${selectedNode.cooldownSec}s CD"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = UiGold
                            )
                            Text(selectedNode.desc(lang), style = MaterialTheme.typography.bodyMedium, color = UiCream)
                        }

                        val unlocked = selectedNode.id in state.unlockedSkills
                        val canUnlock = !unlocked && state.skillPoints > 0 && selectedNode.prereqIds.all { it in state.unlockedSkills }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (!unlocked) {
                                PixelButton(
                                    text = if (isId) "Buka Skill (1 SP)" else "Unlock Skill (1 SP)",
                                    enabled = canUnlock,
                                    onClick = { viewModel.unlockSkill(selectedNode.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTagName = "unlock_skill_btn"
                                )
                            } else if (!selectedNode.isPassive) {
                                Text(
                                    text = if (isId) "Pasang ke Slot HUD:" else "Assign to HUD Slot:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UiGold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    for (sIdx in 0..3) {
                                        val isAssigned = state.equippedSkills.getOrNull(sIdx) == selectedNode.id
                                        PixelButton(
                                            text = "S${sIdx + 1}",
                                            selected = isAssigned,
                                            onClick = { viewModel.assignSkillToHudSlot(selectedNode.id, sIdx) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = if (isId) "Aktif Permanen" else "Permanently Active",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WindLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
