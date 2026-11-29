package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import kotlin.math.sin

@Composable
fun MainMenuScreen(
    viewModel: GameViewModel,
    state: GameUiState,
    onOpenSettings: () -> Unit,
    onOpenBestiary: () -> Unit
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    var showNewGameDialog by remember { mutableStateOf(false) }
    var showHostLanDialog by remember { mutableStateOf(false) }
    var showJoinLanDialog by remember { mutableStateOf(false) }
    var parallaxTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            parallaxTick += 0.03f
            delay(33L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UiShadow)
    ) {
        // 3-Layer Sunset Ars Parallax Background (Art Bible 9.2)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Layer 1: Sunset Sky bands (pixel-stepped)
            val skyColors = listOf(
                Color(0xFF1A0F05),
                Color(0xFF3A1F28),
                Color(0xFF6B2D38),
                Color(0xFFA64B2A),
                Color(0xFFC97A3D),
                Color(0xFFE8B464)
            )
            val bandH = (h * 0.65f) / skyColors.size
            skyColors.forEachIndexed { idx, col ->
                drawRect(col, Offset(0f, idx * bandH), Size(w, bandH + 2f))
            }
            // Pixel sun
            val sunX = w * 0.72f
            val sunY = h * 0.36f
            drawRect(Color(0xFFFFE9B0), Offset(sunX - 40f, sunY - 40f), Size(80f, 80f))
            drawRect(Color(0xFFFFFFFF), Offset(sunX - 24f, sunY - 24f), Size(48f, 48f))

            // Layer 2: Distant hills & Ars village silhouette
            val hillShift = (parallaxTick * 8f) % 160f
            drawRect(Color(0xFF3A2A1A), Offset(0f, h * 0.58f), Size(w, h * 0.42f))
            for (i in -1..12) {
                val bx = i * 140f - hillShift
                val bh = if (i % 2 == 0) 65f else 90f
                drawRect(Color(0xFF281C11), Offset(bx, h * 0.58f - bh * 0.4f), Size(110f, bh))
                // House roofs & warm windows
                if (i % 3 == 0) {
                    drawRect(Color(0xFF5C2420), Offset(bx + 15f, h * 0.58f - 48f), Size(64f, 22f))
                    drawRect(Color(0xFFFFD93D), Offset(bx + 36f, h * 0.58f - 18f), Size(14f, 14f))
                }
            }

            // Layer 3: Foreground dark meadow + fireflies
            drawRect(Color(0xFF1E3820), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
            drawRect(Color(0xFF142416), Offset(0f, h * 0.86f), Size(w, h * 0.14f))
            for (f in 0..10) {
                val fx = ((f * 173 + parallaxTick * 22f) % w)
                val fy = h * 0.62f + sin(parallaxTick * 2f + f) * 28f
                drawRect(Color(0xFFFFE9B0), Offset(fx, fy), Size(6f, 6f))
            }
        }

        // Main Content Safe Area
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Logo + Hero Showcase
            Column(
                modifier = Modifier.weight(1.1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Golden Pixel Logo with Brown Outline
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "IRON FIGHT",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                        color = UiShadow,
                        modifier = Modifier.offset(x = 4.dp, y = 4.dp)
                    )
                    Text(
                        text = "IRON FIGHT",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                        color = UiGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isId) "RPG Aksi Fantasi 16-Bit • Offline & LAN Co-op"
                    else "16-Bit Fantasy Action RPG • Offline & LAN Co-op",
                    style = MaterialTheme.typography.bodyLarge,
                    color = UiCream,
                    modifier = Modifier
                        .background(UiShadow.copy(alpha = 0.75f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Animated Hero + Slime preview strip
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier
                        .background(UiShadow.copy(alpha = 0.55f))
                        .border(2.dp, UiGold.copy(alpha = 0.7f))
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    val frameIdx = (parallaxTick * 4f).toInt()
                    val heroBmp = PixelArtAtlas.getPlayerSprite(
                        HeroPath.SWORD, SkinTone.SKIN_1, HairColor.BROWN,
                        Direction.DOWN, PlayerAnimState.IDLE, frameIdx
                    )
                    val mageBmp = PixelArtAtlas.getPlayerSprite(
                        HeroPath.MAGIC, SkinTone.SKIN_2, HairColor.BLONDE,
                        Direction.DOWN, PlayerAnimState.CAST, frameIdx
                    )
                    val slimeBmp = PixelArtAtlas.getMonsterSprite("slime", frameIdx)

                    PixelSpriteView(heroBmp, "Sword Hero", Modifier.size(48.dp, 72.dp))
                    PixelSpriteView(mageBmp, "Magic Hero", Modifier.size(48.dp, 72.dp))
                    PixelSpriteView(slimeBmp, "Slime", Modifier.size(42.dp, 42.dp))
                }
            }

            // Right: Vertical Menu Buttons inside 9-Slice Panel
            PixelPanel(
                modifier = Modifier
                    .width(300.dp)
                    .fillMaxHeight(0.95f),
                contentPadding = PaddingValues(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PixelButton(
                        text = if (isId) "Mulai Baru" else "New Game",
                        icon = Icons.Filled.PlayArrow,
                        onClick = { showNewGameDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "menu_new_game"
                    )
                    PixelButton(
                        text = if (isId) "Lanjutkan" else "Continue",
                        icon = Icons.Filled.Save,
                        enabled = state.hasSaveData,
                        onClick = { viewModel.continueSavedGame() },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "menu_continue"
                    )
                    PixelButton(
                        text = "Host LAN",
                        icon = Icons.Filled.WifiTethering,
                        onClick = { showHostLanDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "menu_host_lan"
                    )
                    PixelButton(
                        text = "Join LAN",
                        icon = Icons.Filled.Wifi,
                        onClick = {
                            viewModel.lan.startDiscoveryScan()
                            showJoinLanDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "menu_join_lan"
                    )
                    PixelButton(
                        text = if (isId) "Bestiarium" else "Bestiary",
                        icon = Icons.Filled.MenuBook,
                        onClick = onOpenBestiary,
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "menu_bestiary"
                    )
                    PixelButton(
                        text = if (isId) "Pengaturan" else "Settings",
                        icon = Icons.Filled.Settings,
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "menu_settings"
                    )
                }
            }
        }

        // Corner version & emblem badge (Art Bible 9.2)
        Text(
            text = "v1.0 • ARS EDITION",
            style = MaterialTheme.typography.labelSmall,
            color = UiGold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp)
                .background(UiShadow.copy(alpha = 0.75f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }

    if (showNewGameDialog) {
        NewGameCharacterDialog(
            isId = isId,
            onDismiss = { showNewGameDialog = false },
            onStart = { name, path, skin, hair ->
                showNewGameDialog = false
                viewModel.startNewGame(name, path, skin, hair)
            }
        )
    }

    if (showHostLanDialog) {
        HostLanDialog(
            viewModel = viewModel,
            isId = isId,
            onDismiss = { showHostLanDialog = false },
            onLaunchGame = {
                showHostLanDialog = false
                if (state.hasSaveData) viewModel.continueSavedGame()
                else viewModel.startNewGame("HostHero", HeroPath.SWORD, SkinTone.SKIN_1, HairColor.BROWN)
            }
        )
    }

    if (showJoinLanDialog) {
        JoinLanDialog(
            viewModel = viewModel,
            isId = isId,
            onDismiss = {
                viewModel.lan.stopDiscoveryScan()
                showJoinLanDialog = false
            },
            onJoined = {
                viewModel.lan.stopDiscoveryScan()
                showJoinLanDialog = false
                if (state.hasSaveData) viewModel.continueSavedGame()
                else viewModel.startNewGame("AllyHero", HeroPath.MAGIC, SkinTone.SKIN_2, HairColor.BLONDE)
            }
        )
    }
}

@Composable
private fun NewGameCharacterDialog(
    isId: Boolean,
    onDismiss: () -> Unit,
    onStart: (String, HeroPath, SkinTone, HairColor) -> Unit
) {
    var name by remember { mutableStateOf("Alden") }
    var path by remember { mutableStateOf(HeroPath.SWORD) }
    var skin by remember { mutableStateOf(SkinTone.SKIN_1) }
    var hair by remember { mutableStateOf(HairColor.BROWN) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.88f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isId) "BUAT PETUALANG BARU" else "CREATE ADVENTURER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = UiGold
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Live Pixel Sprite Preview
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(140.dp)
                            .background(UiShadow)
                            .border(2.dp, UiGold)
                            .padding(12.dp)
                    ) {
                        val bmp = PixelArtAtlas.getPlayerSprite(
                            path, skin, hair, Direction.DOWN, PlayerAnimState.IDLE, 0
                        )
                        PixelSpriteView(bmp, "Preview", Modifier.size(64.dp, 96.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isId) path.labelId else path.labelEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = UiGold
                        )
                        Text(
                            text = "ATK+${path.bonusAtk} MAG+${path.bonusMag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = UiCream
                        )
                    }

                    // Options
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= 14) name = it },
                            label = { Text(if (isId) "Nama Pahlawan" else "Hero Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hero_name_input")
                        )

                        Text(if (isId) "Pilih Jalur:" else "Choose Path:", color = UiGold, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HeroPath.entries.forEach { p ->
                                PixelButton(
                                    text = if (isId) p.labelId.substringAfter(" ") else p.labelEn.substringBefore(" "),
                                    selected = path == p,
                                    onClick = { path = p },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Text(if (isId) "Warna Kulit & Rambut:" else "Skin & Hair Palette:", color = UiGold, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            SkinTone.entries.forEach { s ->
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color(s.mid))
                                        .border(if (skin == s) 3.dp else 1.dp, if (skin == s) UiGold else UiShadow)
                                        .clickable { skin = s }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            HairColor.entries.forEach { h ->
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(Color(h.light))
                                        .border(if (hair == h) 3.dp else 1.dp, if (hair == h) UiGold else UiShadow)
                                        .clickable { hair = h }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    PixelButton(
                        text = if (isId) "Batal" else "Cancel",
                        danger = true,
                        onClick = onDismiss
                    )
                    PixelButton(
                        text = if (isId) "Mulai Petualangan" else "Start Adventure",
                        onClick = { onStart(name, path, skin, hair) },
                        testTagName = "confirm_new_game"
                    )
                }
            }
        }
    }
}

@Composable
private fun HostLanDialog(
    viewModel: GameViewModel,
    isId: Boolean,
    onDismiss: () -> Unit,
    onLaunchGame: () -> Unit
) {
    var roomName by remember { mutableStateOf("Ars Tavern") }
    val status by viewModel.lan.status.collectAsStateWithLifecycle()
    val localIp = remember { viewModel.lan.getLocalIpAddress() }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.width(460.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("HOST LAN CO-OP", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                Text(
                    text = if (isId) "IP Wi-Fi Lokal Anda: $localIp" else "Your Local Wi-Fi IP: $localIp",
                    style = MaterialTheme.typography.bodyLarge,
                    color = UiWhite
                )
                OutlinedTextField(
                    value = roomName,
                    onValueChange = { roomName = it },
                    label = { Text(if (isId) "Nama Ruangan" else "Room Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (status.isActive) {
                    Text(status.statusMessage, color = WindLight, style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End), modifier = Modifier.fillMaxWidth()) {
                    PixelButton(if (isId) "Tutup" else "Close", danger = true, onClick = onDismiss)
                    if (!status.isActive) {
                        PixelButton(if (isId) "Buka Room" else "Open Room", onClick = { viewModel.lan.hostRoom(roomName) })
                    } else {
                        PixelButton(if (isId) "Masuk Game" else "Enter World", onClick = onLaunchGame)
                    }
                }
            }
        }
    }
}

@Composable
private fun JoinLanDialog(
    viewModel: GameViewModel,
    isId: Boolean,
    onDismiss: () -> Unit,
    onJoined: () -> Unit
) {
    var manualIp by remember { mutableStateOf("192.168.1.") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val rooms by viewModel.lan.discoveredRooms.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(modifier = Modifier.width(480.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("JOIN LAN CO-OP", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                Text(
                    text = if (isId) "Mencari ruangan di Wi-Fi lokal..." else "Scanning local Wi-Fi rooms...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UiCream
                )
                if (rooms.isNotEmpty()) {
                    rooms.forEach { room ->
                        PixelButton(
                            text = "${room.roomName} (${room.hostIp}) • ${room.playerCount}P",
                            onClick = {
                                viewModel.lan.joinRoom(room.hostIp, onConnected = onJoined, onError = { errorText = it })
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                OutlinedTextField(
                    value = manualIp,
                    onValueChange = { manualIp = it },
                    label = { Text(if (isId) "IP Host Manual" else "Manual Host IP") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(errorText!!, color = FireLight, style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End), modifier = Modifier.fillMaxWidth()) {
                    PixelButton(if (isId) "Batal" else "Cancel", danger = true, onClick = onDismiss)
                    PixelButton(
                        text = if (isId) "Gabung" else "Connect",
                        onClick = {
                            viewModel.lan.joinRoom(manualIp.trim(), onConnected = onJoined, onError = { errorText = it })
                        }
                    )
                }
            }
        }
    }
}
