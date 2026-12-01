package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.AppLanguage
import com.example.model.CharacterAppearance
import com.example.model.CharacterGender
import com.example.model.CreationMode
import com.example.model.Direction
import com.example.model.GameCatalog
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.HeroAccessory
import com.example.model.HeroPath
import com.example.model.OutfitStyle
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.pixel.HudFrameStyle
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.EarthLight
import com.example.ui.theme.LightningLight
import com.example.ui.theme.UiCream
import com.example.ui.theme.UiDarkBrown
import com.example.ui.theme.UiGold
import com.example.ui.theme.UiMediumBrown
import com.example.ui.theme.UiShadow
import com.example.ui.theme.UiWhite
import com.example.ui.theme.WindLight
import kotlinx.coroutines.delay

@Composable
fun CharacterCreationScreen(
    viewModel: GameViewModel,
    state: GameUiState
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID

    var creationMode by remember { mutableStateOf(CreationMode.PED_CUSTOM) }
    var selectedPresetId by remember { mutableStateOf(GameCatalog.premadePresets.first().id) }
    var heroName by remember { mutableStateOf("Alden") }
    var path by remember { mutableStateOf(HeroPath.SWORD) }
    var skin by remember { mutableStateOf(SkinTone.SKIN_1) }
    var hairColor by remember { mutableStateOf(HairColor.BROWN) }
    var gender by remember { mutableStateOf(CharacterGender.MALE) }
    var hairStyle by remember { mutableStateOf(HairStyle.SHORT) }
    var outfitStyle by remember { mutableStateOf(OutfitStyle.DEFAULT) }
    var accessory by remember { mutableStateOf(HeroAccessory.NONE) }

    val appearance = remember(gender, hairStyle, outfitStyle, accessory) {
        CharacterAppearance(
            gender = gender,
            hairStyle = hairStyle,
            outfitStyle = outfitStyle,
            accessory = accessory
        )
    }

    // Turntable preview state (4-way rotation + animation pose)
    val rotateOrder = remember {
        listOf(Direction.DOWN, Direction.RIGHT, Direction.UP, Direction.LEFT)
    }
    var dirIndex by remember { mutableIntStateOf(0) }
    var autoRotate by remember { mutableStateOf(true) }
    var previewAnim by remember { mutableStateOf(PlayerAnimState.IDLE) }
    var animTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(autoRotate) {
        while (true) {
            delay(130L)
            animTick++
            if (autoRotate && animTick % 12 == 0) {
                dirIndex = (dirIndex + 1) % rotateOrder.size
            }
        }
    }

    val previewDir = rotateOrder[dirIndex]

    val maleNames = remember { listOf("Alden", "Kael", "Garrick", "Varyn", "Rowan", "Cedric") }
    val femaleNames = remember { listOf("Aria", "Lyra", "Sera", "Elara", "Mira", "Nadia") }

    fun applyPreset(presetId: String) {
        val p = GameCatalog.premadePresets.firstOrNull { it.id == presetId } ?: return
        selectedPresetId = p.id
        heroName = p.defaultHeroName
        path = p.path
        skin = p.skin
        hairColor = p.hair
        gender = p.appearance.gender
        hairStyle = p.appearance.hairStyle
        outfitStyle = p.appearance.outfitStyle
        accessory = p.appearance.accessory
    }

    fun randomizeCharacter() {
        val g = gender
        val pool = if (g == CharacterGender.FEMALE) femaleNames else maleNames
        heroName = pool.random()
        path = HeroPath.entries.random()
        skin = SkinTone.entries.random()
        hairColor = HairColor.entries.random()
        hairStyle = HairStyle.entries.random()
        outfitStyle = OutfitStyle.entries.random()
        accessory = HeroAccessory.entries.random()
        creationMode = CreationMode.PED_CUSTOM
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UiShadow)
    ) {
        // Subtle 16-bit studio atmospheric bands
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(Color(0xFF1A100A), Offset.Zero, Size(w, h))
            drawRect(Color(0xFF281910), Offset(0f, h * 0.25f), Size(w, h * 0.75f))
            drawRect(Color(0xFF332014), Offset(0f, h * 0.68f), Size(w, h * 0.32f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Studio Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PixelButton(
                        text = if (isId) "Kembali" else "Back",
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        danger = true,
                        onClick = { viewModel.backToMainMenuFromCreation() },
                        testTagName = "cc_back_btn"
                    )
                    Column {
                        Text(
                            text = if (isId) "PEMBUATAN KARAKTER" else "CHARACTER CREATION",
                            style = MaterialTheme.typography.headlineMedium,
                            color = UiGold
                        )
                        Text(
                            text = if (isId) "Pilih Gender, Karakter Jadi (Pre-Made), atau Kustom Ped"
                            else "Choose Gender, Pre-Made Hero, or Custom Ped",
                            style = MaterialTheme.typography.bodyMedium,
                            color = UiCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Mode Switcher Pills in Header
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CreationMode.entries.forEach { mode ->
                        PixelButton(
                            text = mode.label(lang),
                            selected = creationMode == mode,
                            onClick = {
                                creationMode = mode
                                if (mode == CreationMode.PREMADE) {
                                    applyPreset(selectedPresetId)
                                }
                            },
                            testTagName = "mode_${mode.id}"
                        )
                    }
                }
            }

            // Main Split Studio: Left Turntable Preview | Right Customization Controls
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT: Rotating 360 Turntable + HUD Portrait Preview + Role Stats
                PixelPanel(
                    modifier = Modifier
                        .weight(0.37f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Top Row inside preview: Direction label + Live Circular HUD Portrait
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = heroName.ifBlank { "Alden" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${gender.label(lang)} • ${if (isId) path.labelId else path.labelEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UiCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            // Live HUD Portrait Badge (matches in-game HUD top-left)
                            val frameBmp = remember { PixelArtAtlas.getRoundFrame(HudFrameStyle.GOLD) }
                            val portraitBmp = remember(path, skin, hairColor, appearance) {
                                PixelArtAtlas.getHeroPortrait(path, skin, hairColor, appearance)
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("cc_portrait_preview"),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelSpriteView(frameBmp, null, Modifier.fillMaxSize())
                                PixelSpriteView(
                                    bitmap = portraitBmp,
                                    contentDescription = "HUD Portrait Preview",
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }

                        // Rotating Sprite Turntable Stage
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(UiShadow)
                                .border(2.dp, UiMediumBrown)
                                .padding(vertical = 8.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val spriteBmp = PixelArtAtlas.getPlayerSprite(
                                    path = path,
                                    skin = skin,
                                    hair = hairColor,
                                    dir = previewDir,
                                    anim = previewAnim,
                                    frame = animTick,
                                    appearance = appearance
                                )
                                Box(contentAlignment = Alignment.BottomCenter) {
                                    // Ground shadow disc
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp, 14.dp)
                                            .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                                    )
                                    PixelSpriteView(
                                        bitmap = spriteBmp,
                                        contentDescription = "Character Preview ${previewDir.id}",
                                        modifier = Modifier
                                            .size(72.dp, 108.dp)
                                            .testTag("cc_sprite_preview")
                                    )
                                }
                                Text(
                                    text = "${if (isId) "Arah" else "Facing"}: ${previewDir.id.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EarthLight
                                )
                            }
                        }

                        // Manual + Auto Rotate Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    autoRotate = false
                                    dirIndex = (dirIndex + rotateOrder.size - 1) % rotateOrder.size
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .background(UiDarkBrown)
                                    .border(1.dp, UiGold)
                                    .testTag("cc_rotate_left")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.RotateLeft,
                                    contentDescription = if (isId) "Putar Kiri" else "Rotate Left",
                                    tint = UiGold
                                )
                            }

                            IconButton(
                                onClick = { autoRotate = !autoRotate },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .background(if (autoRotate) UiMediumBrown else UiDarkBrown)
                                    .border(1.dp, if (autoRotate) UiWhite else UiGold)
                                    .testTag("cc_auto_rotate")
                            ) {
                                Icon(
                                    imageVector = if (autoRotate) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isId) "Putar Otomatis" else "Auto Rotate",
                                    tint = if (autoRotate) UiWhite else UiGold
                                )
                            }

                            IconButton(
                                onClick = {
                                    autoRotate = false
                                    dirIndex = (dirIndex + 1) % rotateOrder.size
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .background(UiDarkBrown)
                                    .border(1.dp, UiGold)
                                    .testTag("cc_rotate_right")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                    contentDescription = if (isId) "Putar Kanan" else "Rotate Right",
                                    tint = UiGold
                                )
                            }
                        }

                        // Animation Pose Chips (Idle / Walk / Attack)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val poses = listOf(
                                PlayerAnimState.IDLE to "Idle",
                                PlayerAnimState.WALK to (if (isId) "Jalan" else "Walk"),
                                PlayerAnimState.ATTACK to (if (isId) "Serang" else "Attack")
                            )
                            poses.forEach { (pose, label) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .background(if (previewAnim == pose) UiMediumBrown else UiShadow)
                                        .border(1.dp, if (previewAnim == pose) UiWhite else UiGold)
                                        .clickable { previewAnim = pose }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (previewAnim == pose) UiWhite else UiCream,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Role Stat & Starter Skill Card
                        val starterSkillId = when (path) {
                            HeroPath.SWORD -> "sw_slash"
                            HeroPath.MAGIC -> "mg_fireball"
                            HeroPath.SUPPORT -> "sp_heal"
                            HeroPath.ASSASSIN -> "as_shadow_step"
                            HeroPath.ARCHER -> "ar_pierce_shot"
                            HeroPath.BANDIT -> "bd_pilfer_strike"
                            HeroPath.ROYAL_GUARD -> "rg_aegis_bastion"
                        }
                        val starterSkill = GameCatalog.skillMap[starterSkillId]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(UiShadow)
                                .border(1.dp, UiMediumBrown)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "HP+${path.bonusHp} MP+${path.bonusMp} ATK+${path.bonusAtk} MAG+${path.bonusMag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = UiCream
                            )
                            Text(
                                text = "DEF+${path.bonusDef} SPD${if (path.bonusSpd >= 0) "+" else ""}${path.bonusSpd} CRIT+${(path.bonusCrit * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = WindLight
                            )
                            if (starterSkill != null) {
                                Text(
                                    text = "${if (isId) "Skill Awal" else "Starter"}: ${starterSkill.name(lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightningLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // RIGHT: Gender, Name, Pre-Made vs Ped Customization, Role & Confirm
                PixelPanel(
                    modifier = Modifier
                        .weight(0.63f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // 1. Name & Gender Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = heroName,
                                    onValueChange = { if (it.length <= 14) heroName = it },
                                    label = { Text(if (isId) "Nama Karakter" else "Character Name") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = UiWhite,
                                        unfocusedTextColor = UiCream,
                                        focusedBorderColor = UiGold,
                                        unfocusedBorderColor = UiMediumBrown,
                                        focusedLabelColor = UiGold,
                                        unfocusedLabelColor = UiCream
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hero_name_input")
                                )
                                IconButton(
                                    onClick = {
                                        val pool = if (gender == CharacterGender.FEMALE) femaleNames else maleNames
                                        heroName = pool.random()
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .background(UiShadow)
                                        .border(1.dp, UiGold)
                                        .testTag("cc_random_name")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shuffle,
                                        contentDescription = if (isId) "Acak Nama" else "Random Name",
                                        tint = UiGold
                                    )
                                }
                            }

                            // Gender Choice (Male / Female)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isId) "Gender:" else "Gender:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CharacterGender.entries.forEach { g ->
                                        PixelButton(
                                            text = g.label(lang),
                                            selected = gender == g,
                                            onClick = { gender = g },
                                            modifier = Modifier.weight(1f),
                                            testTagName = "gender_${g.id}"
                                        )
                                    }
                                }
                            }

                            if (creationMode == CreationMode.PREMADE) {
                                // PRE-MADE HEROES
                                Text(
                                    text = if (isId) "Pilih Karakter Jadi (Pre-Made):" else "Select Pre-Made Hero:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                GameCatalog.premadePresets.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { preset ->
                                            val isSelected = selectedPresetId == preset.id
                                            val thumb = PixelArtAtlas.getPlayerSprite(
                                                path = preset.path,
                                                skin = preset.skin,
                                                hair = preset.hair,
                                                dir = Direction.DOWN,
                                                anim = PlayerAnimState.IDLE,
                                                frame = 0,
                                                appearance = preset.appearance
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .background(if (isSelected) UiMediumBrown else UiShadow)
                                                    .border(
                                                        width = if (isSelected) 2.dp else 1.dp,
                                                        color = if (isSelected) UiWhite else UiGold
                                                    )
                                                    .clickable { applyPreset(preset.id) }
                                                    .padding(8.dp)
                                                    .testTag("preset_${preset.id}"),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                PixelSpriteView(thumb, preset.title(lang), Modifier.size(36.dp, 54.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = preset.title(lang),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (isSelected) UiWhite else UiGold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${preset.appearance.gender.label(lang)} • ${if (isId) preset.path.labelId else preset.path.labelEn}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = WindLight,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = preset.desc(lang),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = UiCream,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                PixelButton(
                                    text = if (isId) "Ubah Lebih Detail di Ped (Kustom)" else "Customize Further in Ped",
                                    onClick = { creationMode = CreationMode.PED_CUSTOM },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTagName = "cc_tweak_in_ped"
                                )
                            } else {
                                // PED (CUSTOM) FULL EDITOR
                                // Role / Path (7)
                                Text(
                                    text = if (isId) "Role / Jalur Pertarungan (7):" else "Combat Role / Path (7):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                HeroPath.entries.chunked(4).forEach { rowPaths ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowPaths.forEach { p ->
                                            val shortLabel = when (p) {
                                                HeroPath.SWORD -> if (isId) "Pedang" else "Sword"
                                                HeroPath.MAGIC -> if (isId) "Sihir" else "Magic"
                                                HeroPath.SUPPORT -> if (isId) "Dukung" else "Support"
                                                HeroPath.ASSASSIN -> "Assassin"
                                                HeroPath.ARCHER -> if (isId) "Pemanah" else "Archer"
                                                HeroPath.BANDIT -> "Bandit"
                                                HeroPath.ROYAL_GUARD -> if (isId) "Penjaga" else "R.Guard"
                                            }
                                            PixelButton(
                                                text = shortLabel,
                                                selected = path == p,
                                                onClick = { path = p },
                                                modifier = Modifier.weight(1f),
                                                testTagName = "role_${p.id}"
                                            )
                                        }
                                        if (rowPaths.size < 4) {
                                            repeat(4 - rowPaths.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }

                                // 6 Skin Tones
                                Text(
                                    text = if (isId) "Warna Kulit (6):" else "Skin Tone (6):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SkinTone.entries.forEach { s ->
                                        val isSel = skin == s
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(Color(s.mid))
                                                .border(
                                                    width = if (isSel) 3.dp else 1.dp,
                                                    color = if (isSel) UiWhite else UiGold
                                                )
                                                .clickable { skin = s }
                                                .testTag("skin_${s.id}"),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(12.dp)
                                                    .background(Color(s.shadow))
                                            )
                                        }
                                    }
                                }

                                // 5 Hair Styles
                                Text(
                                    text = if (isId) "Gaya Rambut (5):" else "Hair Style (5):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    HairStyle.entries.forEach { hs ->
                                        PixelButton(
                                            text = hs.label(lang),
                                            selected = hairStyle == hs,
                                            onClick = { hairStyle = hs },
                                            modifier = Modifier.weight(1f),
                                            testTagName = "hair_style_${hs.id}"
                                        )
                                    }
                                }

                                // 7 Hair Colors
                                Text(
                                    text = if (isId) "Warna Rambut (7):" else "Hair Color (7):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HairColor.entries.forEach { hc ->
                                        val isSel = hairColor == hc
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(Color(hc.light))
                                                .border(
                                                    width = if (isSel) 3.dp else 1.dp,
                                                    color = if (isSel) UiWhite else UiGold
                                                )
                                                .clickable { hairColor = hc }
                                                .testTag("hair_color_${hc.id}"),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(12.dp)
                                                    .background(Color(hc.shadow))
                                            )
                                        }
                                    }
                                }

                                // 6 Outfit Styles
                                Text(
                                    text = if (isId) "Pakaian / Outfit (6):" else "Outfit Style (6):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                OutfitStyle.entries.chunked(3).forEach { rowOutfits ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowOutfits.forEach { os ->
                                            PixelButton(
                                                text = os.label(lang),
                                                selected = outfitStyle == os,
                                                onClick = { outfitStyle = os },
                                                modifier = Modifier.weight(1f),
                                                testTagName = "outfit_${os.id}"
                                            )
                                        }
                                    }
                                }

                                // 6 Accessories
                                Text(
                                    text = if (isId) "Aksesori (6):" else "Accessories (6):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UiGold
                                )
                                HeroAccessory.entries.chunked(3).forEach { rowAccs ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowAccs.forEach { acc ->
                                            PixelButton(
                                                text = acc.label(lang),
                                                selected = accessory == acc,
                                                onClick = { accessory = acc },
                                                modifier = Modifier.weight(1f),
                                                testTagName = "acc_${acc.id}"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Confirmation Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PixelButton(
                                text = if (isId) "Acak Tampilan" else "Randomize",
                                icon = Icons.Filled.Shuffle,
                                onClick = { randomizeCharacter() },
                                testTagName = "cc_randomize_all"
                            )
                            PixelButton(
                                text = if (isId) "Konfirmasi & Mulai" else "Confirm & Start",
                                icon = Icons.Filled.Check,
                                onClick = {
                                    viewModel.startNewGame(
                                        name = heroName,
                                        path = path,
                                        skin = skin,
                                        hair = hairColor,
                                        appearance = appearance
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTagName = "confirm_new_game"
                            )
                        }
                    }
                }
            }
        }
    }
}
