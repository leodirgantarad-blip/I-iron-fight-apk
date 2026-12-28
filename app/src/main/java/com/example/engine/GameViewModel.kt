package com.example.engine

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroAudioManager
import com.example.audio.SfxType
import com.example.data.GameRepository
import com.example.data.IronFightDatabase
import com.example.model.*
import com.example.network.LanCoopManager
import com.example.network.EnemyKilledEvent
import com.example.network.EnemyAttackEvent
import com.example.network.EnemySnapItem
import com.example.ui.theme.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID
import kotlin.math.*
import kotlin.random.Random

data class GameUiState(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val activeModal: ActiveModal = ActiveModal.NONE,
    val hasSaveData: Boolean = false,

    // Hero Identity & Progression
    val heroName: String = "Alden",
    val path: HeroPath = HeroPath.SWORD,
    val skin: SkinTone = SkinTone.SKIN_1,
    val hair: HairColor = HairColor.BROWN,
    val appearance: CharacterAppearance = CharacterAppearance(),
    val level: Int = 1,
    val xp: Int = 0,
    val xpToNext: Int = 100,
    val skillPoints: Int = 2,
    val gold: Int = 150,

    // Live Vitals
    val hp: Int = 120,
    val mp: Int = 50,
    val sta: Int = 100,
    val buffTimer: Float = 0f,
    val dodgeTimer: Float = 0f,
    val hurtInvulnTimer: Float = 0f,

    // World & Kinematics
    val currentZone: ZoneId = ZoneId.ARS,
    val playerX: Float = 368f,
    val playerY: Float = 320f,
    val facing: Direction = Direction.DOWN,
    val animState: PlayerAnimState = PlayerAnimState.IDLE,
    val animTimer: Float = 0f,
    val zoneBannerText: String? = null,
    val zoneBannerTimer: Float = 0f,

    // World Entities
    val enemies: List<ActiveEnemy> = emptyList(),
    val vfxList: List<ActiveVfx> = emptyList(),
    val particles: List<PixelParticle> = emptyList(),
    val projectiles: List<Projectile> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val openedChests: Set<String> = emptySet(),

    // RPG Loadout & Systems
    val inventory: List<InventoryEntry> = emptyList(),
    val equipment: EquipmentLoadout = EquipmentLoadout(),
    val unlockedSkills: Set<String> = setOf("sw_slash"),
    val equippedSkills: List<String?> = listOf("sw_slash", null, null, null),
    val skillCooldowns: Map<String, Float> = emptyMap(),
    val quests: Map<String, QuestProgress> = emptyMap(),
    val questTrackerExpanded: Boolean = true,

    // Interaction & Dialogue
    val activeNpc: NpcSpec? = null,
    val dialoguePage: Int = 0,
    val nearbyInteractPrompt: String? = null,

    // Settings & Perf
    val settings: SettingsState = SettingsState(),
    val fps: Int = 60,
    val tickCounter: Long = 0L,

    // Fase 1: Dynamic Camera & Draggable HUD Edit Mode
    val cameraX: Float = 0f,
    val cameraY: Float = 0f,
    val cameraShake: Float = 0f,
    val viewportWorldW: Float = 360f,
    val viewportWorldH: Float = 220f,
    val isEditHudMode: Boolean = false,

    // Fase 2: Enterable Building Interiors & 0.3s Black Fade Transition
    val currentInteriorId: String? = null,
    val returnOutdoorX: Float = 368f,
    val returnOutdoorY: Float = 320f,
    val transitionFadeAlpha: Float = 0f,

    // Fase 6: Day/Night World Clock (5 phases x 1 real-time hour)
    val worldTimeSeconds: Float = WorldTimeConfig.DEFAULT_START_TIME_SECONDS,

    // Fase 7: Deren Horse Travel State (5-10s route animation, no instant teleport)
    val horseTravel: HorseTravelState? = null,

    // Fase 9: Per-merchant remaining stock tracking (npcId -> itemId -> stock)
    val merchantStock: Map<String, Map<String, Int>> = emptyMap(),

    // Fase 10: Branching Dialogue, Saved Story Flags & Chapter Cutscenes
    val currentDialogueNodeId: String? = null,
    val storyFlags: Map<String, String> = emptyMap(),
    val viewedChapters: Set<Int> = emptySet(),
    val activeCutsceneChapter: Int? = null,
    val cutsceneSlideIndex: Int = 0,

    // Fase 11: Endless Dungeon State & Highest Floor Persistence
    val currentDungeonFloor: Int = 1,
    val highestDungeonFloor: Int = 0,
    val dungeonFloorCleared: Boolean = false,
    val dungeonReturnZone: ZoneId = ZoneId.FOREST,
    val dungeonReturnX: Float = 944f,
    val dungeonReturnY: Float = 208f
) {
    fun activeInterior(): InteriorMap? = currentInteriorId?.let { GameCatalog.interiors[it] }
    fun currentTimePhase(): TimePhase = WorldTimeHelper.currentPhase(worldTimeSeconds)
    fun remainingShopStock(npcId: String, itemId: String): Int {
        val npcMap = merchantStock[npcId]
        if (npcMap != null && itemId in npcMap) {
            return npcMap[itemId] ?: 0
        }
        val item = GameCatalog.getItem(itemId) ?: return 0
        return EconomyHelper.defaultStockForItem(item)
    }

    fun computeStats(): HeroStats {
        var hpB = 80 + (level - 1) * 18 + path.bonusHp
        var mpB = 30 + (level - 1) * 8 + path.bonusMp
        val staB = 100 + (level - 1) * 4
        var atkB = 12 + (level - 1) * 4 + path.bonusAtk
        var magB = 10 + (level - 1) * 4 + path.bonusMag
        var defB = 6 + (level - 1) * 2 + path.bonusDef
        var spdB = 115 + (level - 1) * 2 + path.bonusSpd
        var crit = 0.08f + path.bonusCrit

        equipment.allEquippedIds().forEach { id ->
            val item = GameCatalog.getItem(id) ?: return@forEach
            hpB += item.hpBonus
            mpB += item.mpBonus
            atkB += item.atkBonus
            magB += item.magBonus
            defB += item.defBonus
            spdB += item.spdBonus
            if (item.id == "lucky_charm") crit += 0.15f
        }

        if ("ps_vitality" in unlockedSkills) hpB += 50
        if ("ps_wisdom" in unlockedSkills) mpB += 35
        if ("ps_swiftness" in unlockedSkills) spdB += 12
        if ("ps_crit" in unlockedSkills) crit += 0.15f
        if ("ps_steel_body" in unlockedSkills) { defB += 18; hpB += 80 }
        if ("ps_ascension" in unlockedSkills) { atkB += 25; magB += 25; hpB += 100 }

        if (buffTimer > 0f) {
            atkB = (atkB * 1.3f).toInt()
            magB = (magB * 1.3f).toInt()
            defB = (defB * 1.2f).toInt()
        }

        return HeroStats(hpB, mpB, staB, atkB, magB, defB, spdB, crit.coerceAtMost(0.65f))
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = IronFightDatabase.getInstance(application)
    private val repository = GameRepository(db)
    val audio = RetroAudioManager(application)
    val lan = LanCoopManager()

    private val lanActive: Boolean get() = lan.status.value.isActive
    private val lanIsHost: Boolean get() = lanActive && lan.status.value.isHost
    private val lanIsClient: Boolean get() = lanActive && !lan.status.value.isHost

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    @Volatile private var joyX = 0f
    @Volatile private var joyY = 0f
    @Volatile private var keyX = 0f
    @Volatile private var keyY = 0f
    @Volatile private var padX = 0f
    @Volatile private var padY = 0f
    @Volatile private var tapTargetX: Float? = null
    @Volatile private var tapTargetY: Float? = null
    @Volatile private var attackCooldown = 0f
    @Volatile private var autoAttackCooldown = 0f
    @Volatile private var staRegenAccum = 0f
    @Volatile private var mpRegenAccum = 0f
    @Volatile private var lanSyncAccum = 0f
    @Volatile private var autoSaveAccum = 0f
    @Volatile private var isTransitioning = false

    private var loopJob: Job? = null

    init {
        viewModelScope.launch {
            repository.saveFlow.collect { save ->
                _uiState.update { it.copy(hasSaveData = save != null) }
            }
        }
        viewModelScope.launch {
            repository.settingsFlow.collect { entity ->
                val parsed = repository.parseSettings(entity)
                audio.bgmVolume = parsed.bgmVolume
                audio.sfxVolume = parsed.sfxVolume
                audio.vibrationEnabled = parsed.vibration
                _uiState.update { it.copy(settings = parsed) }
            }
        }
        audio.startBgm()
    
        viewModelScope.launch {
            lan.enemySnapshots.collect { snap ->
                if (!lanIsClient) return@collect
                val st = _uiState.value
                val snapNonNull = snap ?: return@collect
                if (snapNonNull.zoneId != st.currentZone.id.toString()) return@collect
                val converted = snapNonNull.items.mapNotNull { item ->
                    val spec = GameCatalog.monsters.firstOrNull { it.id.toString() == item.specId } ?: return@mapNotNull null
                    ActiveEnemy(
                        uid = item.uid, spec = spec,
                        x = item.x, y = item.y,
                        spawnX = item.x, spawnY = item.y,
                        hp = item.hp, maxHp = item.maxHp,
                        facing = Direction.entries.firstOrNull { it.name == item.facing } ?: Direction.DOWN,
                        animState = EnemyAnimState.entries.firstOrNull { it.name == item.aiState } ?: EnemyAnimState.IDLE,
                        isDead = item.isDead,
                        respawnTimer = item.respawnTimer,
                        hurtFlash = item.hurtFlash
                    )
                }
                _uiState.update { it.copy(enemies = converted) }
            }
        }
        viewModelScope.launch {
            lan.enemyAttackEvents.collect { ev ->
                if (!lanIsHost) return@collect
                _uiState.update { st ->
                    val idx = st.enemies.indexOfFirst { it.uid == ev.targetUid }
                    if (idx == -1) return@update st
                    val en = st.enemies[idx]
                    if (en.isDead) return@update st
                    val newEnemies = st.enemies.toMutableList()
                    val rem = (en.hp - ev.damage).coerceAtLeast(0)
                    if (rem == 0) {
                        newEnemies[idx] = en.copy(
                            hp = 0, isDead = true,
                            respawnTimer = if (en.spec.isBoss) 35f else 12f,
                            animState = EnemyAnimState.HIT,
                            hurtFlash = 0.2f,
                            telegraphTimer = 0f, attackSwingTimer = 0f
                        )
                        val lf = mutableListOf<com.example.model.FloatingText>()
                        val invCopy = st.inventory.toMutableList()
                        val questsCopy = st.quests.toMutableMap()
                        val rw = handleEnemyDefeated(
                            en.spec, invCopy, questsCopy, lf, en.x, en.y, st.settings.language,
                            if (st.currentZone == ZoneId.ENDLESS_DUNGEON) st.currentDungeonFloor else 0
                        )
                        lan.sendEnemyKilled(en.uid, ev.fromPeerId, rw.first, rw.second)
                        st.copy(enemies = newEnemies, inventory = invCopy, quests = questsCopy, floatingTexts = (st.floatingTexts + lf).takeLast(64))
                    } else {
                        newEnemies[idx] = en.copy(
                            hp = rem, hurtFlash = 0.2f,
                            bossPhase = computeBossPhase(en.spec, rem, en.maxHp, en.bossPhase),
                            animState = if (en.telegraphTimer > 0f) EnemyAnimState.ATTACK else EnemyAnimState.HIT
                        )
                        st.copy(enemies = newEnemies)
                    }
                }
            }
        }
        viewModelScope.launch {
            lan.enemyKilledEvents.collect { ev ->
                if (!lanIsClient) return@collect
                if (ev.killerPeerId == lan.localPeerId) {
                    _uiState.update { it.copy(xp = it.xp + ev.xp, gold = it.gold + ev.gold) }
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(100)
                if (lanIsHost) {
                    val st = _uiState.value
                    val items = st.enemies.map { en ->
                        EnemySnapItem(
                            uid = en.uid, specId = en.spec.id.toString(),
                            x = en.x, y = en.y,
                            hp = en.hp, maxHp = en.maxHp,
                            facing = en.facing.name, aiState = en.animState.name,
                            isDead = en.isDead, respawnTimer = en.respawnTimer,
                            hurtFlash = en.hurtFlash
                        )
                    }
                    lan.sendEnemySnapshot(st.currentZone.id.toString(), items)
                }
            }
        }
        }

    fun setJoystickVector(dx: Float, dy: Float) {
        joyX = dx.coerceIn(-1f, 1f)
        joyY = dy.coerceIn(-1f, 1f)
        if (abs(dx) > 0.05f || abs(dy) > 0.05f) {
            tapTargetX = null
            tapTargetY = null
        }
    }

    fun setKeyboardDirection(dx: Float, dy: Float) {
        keyX = dx.coerceIn(-1f, 1f)
        keyY = dy.coerceIn(-1f, 1f)
        if (abs(dx) > 0.05f || abs(dy) > 0.05f) {
            tapTargetX = null
            tapTargetY = null
        }
    }

    fun setGamepadAxis(dx: Float, dy: Float) {
        padX = dx.coerceIn(-1f, 1f)
        padY = dy.coerceIn(-1f, 1f)
        if (abs(dx) > 0.05f || abs(dy) > 0.05f) {
            tapTargetX = null
            tapTargetY = null
        }
    }

    fun setTapMoveTarget(worldX: Float, worldY: Float) {
        if (_uiState.value.settings.controlMode == ControlMode.TAP_TO_MOVE) {
            tapTargetX = worldX
            tapTargetY = worldY
        }
    }

    fun handleCanvasClick(worldX: Float, worldY: Float, isRightClick: Boolean) {
        val s = _uiState.value
        if (s.horseTravel != null || s.screen != AppScreen.GAME || s.activeModal != ActiveModal.NONE || s.isEditHudMode) return
        if (isRightClick) {
            triggerDodge()
            return
        }
        val dxToClick = worldX - s.playerX
        val dyToClick = worldY - s.playerY
        val clickFacing = if (abs(dxToClick) > abs(dyToClick)) {
            if (dxToClick >= 0f) Direction.RIGHT else Direction.LEFT
        } else {
            if (dyToClick >= 0f) Direction.DOWN else Direction.UP
        }
        val clickedEnemy = if (s.currentInteriorId == null) {
            s.enemies.firstOrNull { en ->
                !en.isDead && hypot(en.x - worldX, en.y - worldY) <= max(44f, en.spec.widthPx * 0.65f)
            }
        } else null
        val isRanged = s.path.isRanged ||
            GameCatalog.getItem(s.equipment.weaponId ?: "")?.id?.contains("bow") == true
        if (clickedEnemy != null) {
            _uiState.update { it.copy(facing = clickFacing) }
            if (isRanged || hypot(clickedEnemy.x - s.playerX, clickedEnemy.y - s.playerY) <= 88f) {
                tapTargetX = null
                tapTargetY = null
                triggerBasicAttack()
            } else {
                tapTargetX = clickedEnemy.x
                tapTargetY = clickedEnemy.y
            }
        } else if (hypot(dxToClick, dyToClick) <= 52f) {
            _uiState.update { it.copy(facing = clickFacing) }
            tapTargetX = null
            tapTargetY = null
            triggerBasicAttack()
        } else {
            tapTargetX = worldX
            tapTargetY = worldY
        }
    }

    fun updateViewportSize(viewWidthPx: Float, viewHeightPx: Float, pixelScale: Float) {
        if (viewWidthPx <= 0f || viewHeightPx <= 0f || pixelScale <= 0f) return
        val vw = viewWidthPx / pixelScale
        val vh = viewHeightPx / pixelScale
        val s = _uiState.value
        if (abs(s.viewportWorldW - vw) > 0.5f || abs(s.viewportWorldH - vh) > 0.5f) {
            val interior = s.activeInterior()
            val zoneMap = GameCatalog.zones[s.currentZone]
            val mapW = interior?.width ?: zoneMap?.width ?: 34
            val mapH = interior?.height ?: zoneMap?.height ?: 24
            val (cx, cy) = clampCameraForDimensions(
                s.playerX - vw / 2f,
                s.playerY - vh / 2f,
                mapW,
                mapH,
                vw,
                vh
            )
            _uiState.update {
                it.copy(
                    viewportWorldW = vw,
                    viewportWorldH = vh,
                    cameraX = cx,
                    cameraY = cy
                )
            }
        }
    }

    fun setEditHudMode(enabled: Boolean) {
        audio.playSfx(SfxType.CLICK)
        _uiState.update { it.copy(isEditHudMode = enabled) }
        if (!enabled) commitHudLayout()
    }

    fun moveHudElement(elementId: HudElementId, deltaXDp: Float, deltaYDp: Float) {
        _uiState.update { state ->
            val current = state.settings.hudOffsets[elementId.name] ?: HudOffset()
            val updated = HudOffset(
                xDp = (current.xDp + deltaXDp).coerceIn(-500f, 500f),
                yDp = (current.yDp + deltaYDp).coerceIn(-340f, 340f)
            )
            val nextSettings = state.settings.copy(
                hudOffsets = state.settings.hudOffsets + (elementId.name to updated)
            )
            state.copy(settings = nextSettings)
        }
    }

    fun commitHudLayout() {
        val currentSettings = _uiState.value.settings
        viewModelScope.launch { repository.saveSettings(currentSettings) }
    }

    fun resetHudLayout() {
        audio.playSfx(SfxType.CLICK)
        updateSettings { it.copy(hudOffsets = emptyMap()) }
    }

    fun openCharacterCreation() {
        audio.playSfx(SfxType.CLICK)
        _uiState.update { it.copy(screen = AppScreen.CHARACTER_CREATION) }
    }

    fun backToMainMenuFromCreation() {
        audio.playSfx(SfxType.CLICK)
        _uiState.update { it.copy(screen = AppScreen.MAIN_MENU) }
    }

    fun startNewGame(
        name: String,
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        appearance: CharacterAppearance = CharacterAppearance()
    ) {
        audio.playSfx(SfxType.LEVEL_UP)
        val starterWeapon = when (path) {
            HeroPath.SWORD -> "wooden_sword"
            HeroPath.MAGIC -> "wooden_staff"
            HeroPath.SUPPORT -> "dagger"
            HeroPath.ASSASSIN -> "dagger"
            HeroPath.ARCHER -> "wooden_bow"
            HeroPath.BANDIT -> "dagger"
            HeroPath.ROYAL_GUARD -> "iron_sword"
        }
        val starterSkill = when (path) {
            HeroPath.SWORD -> "sw_slash"
            HeroPath.MAGIC -> "mg_fireball"
            HeroPath.SUPPORT -> "sp_heal"
            HeroPath.ASSASSIN -> "as_shadow_step"
            HeroPath.ARCHER -> "ar_pierce_shot"
            HeroPath.BANDIT -> "bd_pilfer_strike"
            HeroPath.ROYAL_GUARD -> "rg_aegis_bastion"
        }
        val starterArmor = when (path) {
            HeroPath.MAGIC -> "mage_robe"
            HeroPath.ARCHER -> "traveler_cloak"
            HeroPath.ROYAL_GUARD -> "iron_armor"
            else -> "leather_vest"
        }
        val starterEq = EquipmentLoadout(
            weaponId = starterWeapon,
            armorId = starterArmor,
            helmId = "leather_cap",
            bootsId = "leather_boots"
        )
        val starterInv = listOf(
            InventoryEntry("health_potion", 5),
            InventoryEntry("mana_potion", 3),
            InventoryEntry("bread", 3),
            InventoryEntry("iron_ore", 4),
            InventoryEntry("herb", 4),
            InventoryEntry("slime_gel", 2)
        )
        val baseState = GameUiState(
            screen = AppScreen.GAME,
            hasSaveData = true,
            heroName = name.ifBlank { "Alden" },
            path = path,
            skin = skin,
            hair = hair,
            appearance = appearance,
            level = 1,
            xp = 0,
            xpToNext = 100,
            skillPoints = 2,
            gold = 180,
            currentZone = ZoneId.ARS,
            playerX = 11 * 32f + 16f,
            playerY = 10 * 32f + 16f,
            inventory = starterInv,
            equipment = starterEq,
            unlockedSkills = setOf(starterSkill),
            equippedSkills = listOf(starterSkill, null, null, null),
            quests = emptyMap(),
            settings = _uiState.value.settings,
            worldTimeSeconds = WorldTimeConfig.DEFAULT_START_TIME_SECONDS
        )
        val stats = baseState.computeStats()
        val prevState = _uiState.value
        val (initCamX, initCamY) = clampCamera(
            baseState.playerX - prevState.viewportWorldW / 2f,
            baseState.playerY - prevState.viewportWorldH / 2f,
            ZoneId.ARS,
            prevState.viewportWorldW,
            prevState.viewportWorldH
        )
        val ready = baseState.copy(
            hp = stats.maxHp,
            mp = stats.maxMp,
            sta = stats.maxSta,
            enemies = spawnZoneEnemies(ZoneId.ARS),
            zoneBannerText = ZoneId.ARS.title(baseState.settings.language),
            zoneBannerTimer = 2.0f,
            cameraX = initCamX,
            cameraY = initCamY,
            viewportWorldW = prevState.viewportWorldW,
            viewportWorldH = prevState.viewportWorldH,
            activeModal = ActiveModal.CUTSCENE,
            activeCutsceneChapter = 1,
            cutsceneSlideIndex = 0
        )
        _uiState.value = ready
        saveProgress()
        startGameLoop()
    }

    fun continueSavedGame() {
        viewModelScope.launch {
            val save = repository.getSaveOnce() ?: return@launch
            audio.playSfx(SfxType.CLICK)
            val path = HeroPath.entries.firstOrNull { it.id == save.pathId } ?: HeroPath.SWORD
            val skin = SkinTone.entries.firstOrNull { it.id == save.skinId } ?: SkinTone.SKIN_1
            val hair = HairColor.entries.firstOrNull { it.id == save.hairId } ?: HairColor.BROWN
            val appearance = CharacterAppearance(
                gender = CharacterGender.entries.firstOrNull { it.id == save.genderId } ?: CharacterGender.MALE,
                hairStyle = HairStyle.entries.firstOrNull { it.id == save.hairStyleId } ?: HairStyle.SHORT,
                outfitStyle = OutfitStyle.entries.firstOrNull { it.id == save.outfitStyleId } ?: OutfitStyle.DEFAULT,
                accessory = HeroAccessory.entries.firstOrNull { it.id == save.accessoryId } ?: HeroAccessory.NONE
            )
            val zone = ZoneId.entries.firstOrNull { it.id == save.zoneId } ?: ZoneId.ARS
            val prevState = _uiState.value
            val (initCamX, initCamY) = clampCamera(
                save.posX - prevState.viewportWorldW / 2f,
                save.posY - prevState.viewportWorldH / 2f,
                zone,
                prevState.viewportWorldW,
                prevState.viewportWorldH
            )
            val nowMillis = System.currentTimeMillis()
            val elapsedWallSec = ((nowMillis - save.updatedAt).coerceAtLeast(0L)) / 1000f
            val resumedWorldTime = WorldTimeHelper.advanceTime(save.worldTimeSeconds, elapsedWallSec)
            val loadedFlags = repository.parseStringMap(save.storyFlagsJson)
            val loadedChapters = repository.parseIntSet(save.viewedChaptersJson)
            val pendingChapter = StoryQuestHelper.pendingCutsceneChapter(zone, loadedChapters)
            val savedFloor = save.currentDungeonFloor.coerceAtLeast(1)
            val savedBest = save.highestDungeonFloor.coerceAtLeast(0)
            val returnZone = ZoneId.entries.firstOrNull { it.id == save.dungeonReturnZone } ?: ZoneId.FOREST
            val initialEnemies = if (zone == ZoneId.ENDLESS_DUNGEON) {
                spawnEndlessDungeonEnemies(savedFloor)
            } else {
                spawnZoneEnemies(zone)
            }
            val bannerText = if (zone == ZoneId.ENDLESS_DUNGEON) {
                if (prevState.settings.language == AppLanguage.ID) {
                    "Endless Dungeon • Lantai $savedFloor"
                } else {
                    "Endless Dungeon • Floor $savedFloor"
                }
            } else {
                zone.title(prevState.settings.language)
            }
            val loaded = GameUiState(
                screen = AppScreen.GAME,
                hasSaveData = true,
                heroName = save.heroName,
                path = path,
                skin = skin,
                hair = hair,
                appearance = appearance,
                level = save.level,
                xp = save.xp,
                xpToNext = save.level * 100,
                skillPoints = save.skillPoints,
                gold = save.gold,
                hp = save.hp.coerceAtLeast(20),
                mp = save.mp,
                sta = save.sta,
                currentZone = zone,
                playerX = save.posX,
                playerY = save.posY,
                inventory = repository.parseInventory(save.inventoryJson),
                equipment = repository.parseEquipment(save.equipmentJson),
                unlockedSkills = repository.parseStringSet(save.unlockedSkillsJson).ifEmpty { setOf("sw_slash") },
                equippedSkills = repository.parseEquippedSkills(save.equippedSkillsJson),
                quests = repository.parseQuests(save.questsJson),
                openedChests = repository.parseStringSet(save.openedChestsJson),
                enemies = initialEnemies,
                settings = prevState.settings,
                zoneBannerText = bannerText,
                zoneBannerTimer = 2.0f,
                cameraX = initCamX,
                cameraY = initCamY,
                viewportWorldW = prevState.viewportWorldW,
                viewportWorldH = prevState.viewportWorldH,
                worldTimeSeconds = resumedWorldTime,
                storyFlags = loadedFlags,
                viewedChapters = loadedChapters,
                activeModal = if (pendingChapter != null) ActiveModal.CUTSCENE else ActiveModal.NONE,
                activeCutsceneChapter = pendingChapter,
                cutsceneSlideIndex = 0,
                currentDungeonFloor = savedFloor,
                highestDungeonFloor = savedBest,
                dungeonFloorCleared = false,
                dungeonReturnZone = returnZone,
                dungeonReturnX = save.dungeonReturnX,
                dungeonReturnY = save.dungeonReturnY
            )
            val computedStats = loaded.computeStats()
        val loadedWithStats = loaded.copy(
            hp = loaded.hp.coerceAtMost(computedStats.maxHp),
            mp = loaded.mp.coerceAtMost(computedStats.maxMp),
            sta = loaded.sta.coerceAtMost(computedStats.maxSta)
        )
        _uiState.value = loadedWithStats
            saveProgress()
            startGameLoop()
        }
    }

    fun returnToMainMenu() {
        saveProgress()
        loopJob?.cancel()
        loopJob = null
        _uiState.update { it.copy(screen = AppScreen.MAIN_MENU, activeModal = ActiveModal.NONE) }
    }

    fun openModal(modal: ActiveModal) {
        audio.playSfx(SfxType.CLICK)
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun closeModal() {
        audio.playSfx(SfxType.CLICK)
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.NONE,
                activeNpc = null,
                dialoguePage = 0,
                currentDialogueNodeId = null
            )
        }
    }

    fun toggleQuestTracker() {
        _uiState.update { it.copy(questTrackerExpanded = !it.questTrackerExpanded) }
    }

    fun updateSettings(transform: (SettingsState) -> SettingsState) {
        val next = transform(_uiState.value.settings)
        audio.bgmVolume = next.bgmVolume
        audio.sfxVolume = next.sfxVolume
        audio.vibrationEnabled = next.vibration
        _uiState.update { it.copy(settings = next) }
        viewModelScope.launch { repository.saveSettings(next) }
    }

    // ==============================================
    // GAME LOOP (60Hz Simulation)
    // ==============================================
    private fun startGameLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            var lastTime = System.nanoTime()
            var fpsFrames = 0
            var fpsAccum = 0f
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTime = now

                fpsFrames++
                fpsAccum += dt
                val currentFps = if (fpsAccum >= 0.5f) {
                    val f = (fpsFrames / fpsAccum).toInt().coerceIn(1, 120)
                    fpsFrames = 0
                    fpsAccum = 0f
                    f
                } else _uiState.value.fps

                val st = _uiState.value
                if (st.screen == AppScreen.GAME && st.activeModal == ActiveModal.NONE) {
                    stepSimulation(dt, currentFps)
                }
                delay(16L)
            }
        }
    }

    private fun stepSimulation(dt: Float, currentFps: Int) {
        if (isTransitioning) return
        val s = _uiState.value
        val activeHorse = s.horseTravel
        if (activeHorse != null) {
            val nextElapsed = (activeHorse.elapsedSec + dt).coerceAtMost(activeHorse.durationSec)
            val nextWorldTime = WorldTimeHelper.advanceTime(s.worldTimeSeconds, dt)
            if (nextElapsed >= activeHorse.durationSec) {
                _uiState.value = s.copy(
                    horseTravel = null,
                    fps = currentFps,
                    tickCounter = s.tickCounter + 1,
                    worldTimeSeconds = nextWorldTime
                )
                runFadeTransition {
                    travelToZone(
                        activeHorse.toZone,
                        activeHorse.targetTileX * 32f + 16f,
                        activeHorse.targetTileY * 32f + 16f
                    )
                }
            } else {
                _uiState.value = s.copy(
                    horseTravel = activeHorse.copy(elapsedSec = nextElapsed),
                    fps = currentFps,
                    tickCounter = s.tickCounter + 1,
                    worldTimeSeconds = nextWorldTime
                )
            }
            return
        }
        val stats = s.computeStats()
        val zoneMap = GameCatalog.zones[s.currentZone] ?: return
        val interior = s.activeInterior()
        val activeW = interior?.width ?: zoneMap.width
        val activeH = interior?.height ?: zoneMap.height
        val activeTiles = interior?.tiles ?: zoneMap.tiles

        // Timers
        attackCooldown = (attackCooldown - dt).coerceAtLeast(0f)
        autoAttackCooldown = (autoAttackCooldown - dt).coerceAtLeast(0f)
        val nextBuff = (s.buffTimer - dt).coerceAtLeast(0f)
        val nextDodge = (s.dodgeTimer - dt).coerceAtLeast(0f)
        val nextHurt = (s.hurtInvulnTimer - dt).coerceAtLeast(0f)
        val nextBannerTimer = (s.zoneBannerTimer - dt).coerceAtLeast(0f)
        val nextCooldowns = s.skillCooldowns.mapValues { (_, v) -> (v - dt).coerceAtLeast(0f) }

        // Regen MP & Stamina
        var nextSta = s.sta
        var nextMp = s.mp
        staRegenAccum += dt * (if (s.currentZone.isSafeHub || interior != null) 22f else 14f)
        if (staRegenAccum >= 1f) {
            val add = staRegenAccum.toInt()
            staRegenAccum -= add
            nextSta = (nextSta + add).coerceAtMost(stats.maxSta)
        }
        mpRegenAccum += dt * (if (s.currentZone.isSafeHub || interior != null) 8f else 3f)
        if (mpRegenAccum >= 1f) {
            val add = mpRegenAccum.toInt()
            mpRegenAccum -= add
            nextMp = (nextMp + add).coerceAtMost(stats.maxMp)
        }

        // Player Movement (combining Touch Joystick, Keyboard, Gamepad, Mouse/Tap cleanly)
        var mvX = (joyX + keyX + padX).coerceIn(-1.5f, 1.5f)
        var mvY = (joyY + keyY + padY).coerceIn(-1.5f, 1.5f)
        if (abs(mvX) > 0.08f || abs(mvY) > 0.08f) {
            tapTargetX = null
            tapTargetY = null
        } else if (tapTargetX != null && tapTargetY != null) {
            val dx = tapTargetX!! - s.playerX
            val dy = tapTargetY!! - s.playerY
            val dist = hypot(dx, dy)
            if (dist > 6f) {
                mvX = dx / dist
                mvY = dy / dist
            } else {
                tapTargetX = null
                tapTargetY = null
            }
        }

        val speedMult = if (nextDodge > 0f) 2.35f else 1.0f
        val moveSpeed = stats.spd * speedMult
        var px = s.playerX
        var py = s.playerY
        var facing = s.facing
        var anim = s.animState

        val moving = abs(mvX) > 0.08f || abs(mvY) > 0.08f
        if (moving) {
            val norm = hypot(mvX, mvY).coerceAtLeast(1f)
            val vx = (mvX / norm) * moveSpeed * dt
            val vy = (mvY / norm) * moveSpeed * dt
            if (!collidesWithGrid(activeW, activeH, activeTiles, px + vx, py)) px += vx
            if (!collidesWithGrid(activeW, activeH, activeTiles, px, py + vy)) py += vy
            facing = if (abs(mvX) > abs(mvY)) {
                if (mvX > 0) Direction.RIGHT else Direction.LEFT
            } else {
                if (mvY > 0) Direction.DOWN else Direction.UP
            }
            if (anim == PlayerAnimState.IDLE) anim = PlayerAnimState.WALK
        } else if (anim == PlayerAnimState.WALK) {
            anim = PlayerAnimState.IDLE
        }

        // Seamless walk-out when walking down onto the entrance/exit door inside a building
        if (interior != null && moving && mvY > 0.25f) {
            val exitDx = interior.exitTileX * 32f + 16f - px
            val exitDy = interior.exitTileY * 32f + 16f - py
            if (hypot(exitDx, exitDy) <= 14f) {
                exitBuilding()
                return
            }
        }

        var animTimer = s.animTimer + dt
        if (!anim.loop && animTimer >= anim.frameCount.toFloat() / anim.fps) {
            anim = if (moving) PlayerAnimState.WALK else PlayerAnimState.IDLE
            animTimer = 0f
        }

        // Nearby interaction prompt (NPC, Chest, Building Door, Exit Door, Portal)
        val interactPrompt = findNearbyPrompt(s, px, py)

        // Update VFX, Particles & Floating text
        val nextVfx = s.vfxList.mapNotNull { v ->
            val t = v.timer + dt
            if (t >= v.duration) null else v.copy(timer = t)
        }.toMutableList()

        val nextParticles = s.particles.mapNotNull { p ->
            val nl = p.life - dt
            if (nl <= 0f) return@mapNotNull null
            val dragFactor = p.drag.pow(dt * 60f)
            var nvx = p.vx * dragFactor
            var nvy = (p.vy + p.gravity * dt) * dragFactor
            if (p.spinRate != 0f) {
                val ang = p.spinRate * dt
                val c = cos(ang)
                val sn = sin(ang)
                val rvx = nvx * c - nvy * sn
                val rvy = nvx * sn + nvy * c
                nvx = rvx
                nvy = rvy
            }
            p.copy(
                x = p.x + nvx * dt,
                y = p.y + nvy * dt,
                endX = p.endX + nvx * dt * 0.35f,
                endY = p.endY + nvy * dt * 0.35f,
                vx = nvx,
                vy = nvy,
                life = nl
            )
        }.toMutableList()

        val nextFloats = s.floatingTexts.mapNotNull { ft ->
            val t = ft.timer - dt
            if (t <= 0f) null else ft.copy(y = ft.y - 24f * dt, timer = t)
        }.toMutableList()

        // Update Enemies & Combat (indoors is peaceful sanctuary)
        var nextHp = s.hp
        var nextXp = s.xp
        var nextLevel = s.level
        var nextSp = s.skillPoints
        var nextGold = s.gold
        var nextHurtTimer = nextHurt
        val nextInv = s.inventory.toMutableList()
        val nextQuests = s.quests.toMutableMap()
        val nextEnemies = s.enemies.toMutableList()
        val nextProjectiles = mutableListOf<Projectile>()

        if (interior == null) {
        // Step Projectiles
        for (proj in s.projectiles) {
            val nx = proj.x + proj.vx * dt
            val ny = proj.y + proj.vy * dt
            val nLife = proj.life - dt
            if (nLife <= 0f || collidesWithGrid(activeW, activeH, activeTiles, nx, ny)) {
                if (collidesWithGrid(activeW, activeH, activeTiles, nx, ny)) {
                    nextParticles.addAll(ParticleEmitter.emitHitImpact(proj.element, proj.x, proj.y, false, s.settings.effectQuality))
                }
                continue
            }

            var hit = false
            if (proj.fromPlayer) {
                for (i in nextEnemies.indices) {
                    val en = nextEnemies[i]
                    if (en.isDead) continue
                    val hitR = (en.spec.widthPx * 0.45f).coerceAtLeast(18f)
                    if (hypot(nx - en.x, ny - en.y) <= hitR) {
                        val crit = Random.nextFloat() < stats.critChance
                        val dmg = if (crit) (proj.damage * 1.6f).toInt() else proj.damage
                                                if (lanIsClient) {
                            lan.sendEnemyAttack(en.uid, dmg)
                            hit = true
                            break
                        }
val rem = (en.hp - dmg).coerceAtLeast(0)
                        val impactType = when (proj.element) {
                            ElementType.FIRE -> "fire_burst"
                            ElementType.WATER -> "water_burst"
                            ElementType.WIND -> "wind_vortex"
                            ElementType.EARTH -> "earth_shatter"
                            ElementType.LIGHTNING -> "lightning"
                            ElementType.DARK -> "dark_nova"
                            ElementType.HOLY -> "holy_ray"
                            ElementType.PHYSICAL -> "impact"
                        }
                        nextVfx.add(ActiveVfx(UUID.randomUUID().toString(), impactType, en.x, en.y, duration = 0.42f))
                        nextParticles.addAll(ParticleEmitter.emitHitImpact(proj.element, en.x, en.y, crit, s.settings.effectQuality))
                        nextFloats.add(FloatingText(UUID.randomUUID().toString(), if (crit) "$dmg!" else "$dmg", en.x, en.y - 24f, if (crit) FireLight else UiWhite))
                        audio.playSfx(SfxType.HIT)
                        if (rem == 0) {
                            nextEnemies[i] = en.copy(
                                hp = 0,
                                isDead = true,
                                respawnTimer = if (en.spec.isBoss) 35f else 12f,
                                animState = EnemyAnimState.HIT,
                                telegraphTimer = 0f,
                                attackSwingTimer = 0f
                            )
                            val reward = handleEnemyDefeated(
                                en.spec, nextInv, nextQuests, nextFloats, en.x, en.y, s.settings.language,
                                dungeonFloor = if (s.currentZone == ZoneId.ENDLESS_DUNGEON) s.currentDungeonFloor else 0
                            )
                            nextXp += reward.first
                            nextGold += if (s.path == HeroPath.BANDIT) (reward.second * 1.2f).toInt() else reward.second
                        } else {
                            val newPhase = computeBossPhase(en.spec, rem, en.maxHp, en.bossPhase)
                            if (newPhase > en.bossPhase) {
                                audio.playSfx(SfxType.BOSS_PHASE)
                                nextFloats.add(FloatingText(UUID.randomUUID().toString(), "PHASE $newPhase!", en.x, en.y - 48f, FireMid))
                            }
                            nextEnemies[i] = en.copy(
                                hp = rem,
                                hurtFlash = 0.18f,
                                bossPhase = newPhase,
                                animState = if (en.telegraphTimer > 0f) EnemyAnimState.ATTACK else EnemyAnimState.HIT
                            )
                        }
                        hit = true
                        break
                    }
                }
            } else {
                if (nextHurtTimer <= 0f && nextDodge <= 0f && hypot(nx - px, ny - py) <= 20f) {
                    val taken = (proj.damage - stats.def / 2).coerceAtLeast(3)
                    nextHp = (nextHp - taken).coerceAtLeast(0)
                    nextHurtTimer = 0.55f
                    audio.playSfx(SfxType.HIT)
                    audio.vibrate(45L)
                    nextParticles.addAll(ParticleEmitter.emitHitImpact(proj.element, px, py, false, s.settings.effectQuality))
                    nextFloats.add(FloatingText(UUID.randomUUID().toString(), "-$taken", px, py - 24f, UiBloodRed))
                    hit = true
                }
            }
            if (!hit) {
                val movedProj = proj.copy(x = nx, y = ny, life = nLife)
                nextProjectiles.add(movedProj)
                nextParticles.addAll(ParticleEmitter.emitProjectileTrail(movedProj, s.tickCounter, s.settings.effectQuality))
            }
        }

        // Step Enemies AI
        for (i in nextEnemies.indices) {
            var en = nextEnemies[i]
            if (en.isDead) {
                if (s.currentZone != ZoneId.ENDLESS_DUNGEON) {
                    val rt = en.respawnTimer - dt
                    if (rt <= 0f) {
                        en = en.copy(
                            x = en.spawnX, y = en.spawnY,
                            hp = en.maxHp, bossPhase = 1, isDead = false, respawnTimer = 0f,
                            telegraphTimer = 0f, attackSwingTimer = 0f, animState = EnemyAnimState.IDLE
                        )
                    } else {
                        en = en.copy(respawnTimer = rt)
                    }
                    nextEnemies[i] = en
                }
                continue
            }

            val hf = (en.hurtFlash - dt).coerceAtLeast(0f)
            val swingT = (en.attackSwingTimer - dt).coerceAtLeast(0f)
            val cd = (en.attackCooldown - dt).coerceAtLeast(0f)
            val distToPlayer = hypot(px - en.x, py - en.y)

            // Boss / monster attack anticipation countdown (melee + ranged) before damage
            if (en.telegraphTimer > 0f) {
                val tt = en.telegraphTimer - dt
                if (tt <= 0f) {
                    if (en.spec.attackRange > 100f) {
                        val rawDx = en.telegraphX - en.x
                        val rawDy = en.telegraphY - en.y
                        val aimDist = hypot(rawDx, rawDy)
                        val (dx, dy) = if (aimDist >= 1f) (rawDx / aimDist) to (rawDy / aimDist) else dirVector(en.facing)
                        nextProjectiles.add(
                            Projectile(UUID.randomUUID().toString(), false, en.spec.element, en.x, en.y, dx * 210f, dy * 210f, en.spec.atk)
                        )
                        en = en.copy(
                            telegraphTimer = 0f,
                            attackSwingTimer = 0.22f,
                            animState = EnemyAnimState.ATTACK,
                            attackCooldown = if (en.bossPhase >= 2) 1.55f else 2.0f,
                            hurtFlash = hf,
                            stateTimer = en.stateTimer + dt
                        )
                    } else {
                        val strikeRadius = if (en.spec.isBoss) 68f else 44f
                        nextVfx.add(ActiveVfx(UUID.randomUUID().toString(), if (en.spec.element == ElementType.DARK) "lightning" else "impact", en.telegraphX, en.telegraphY, duration = 0.45f))
                        nextParticles.addAll(
                            ParticleEmitter.emitAttackParticles(en.spec.element, en.telegraphX, en.telegraphY, en.facing, isSkill = en.spec.isBoss, quality = s.settings.effectQuality)
                        )
                        if (nextHurtTimer <= 0f && nextDodge <= 0f && hypot(px - en.telegraphX, py - en.telegraphY) <= strikeRadius) {
                            val mult = if (en.bossPhase >= 3) 1.35f else if (en.bossPhase == 2) 1.15f else 1f
                            val taken = ((en.spec.atk * mult).toInt() - stats.def / 2).coerceAtLeast(4)
                            nextHp = (nextHp - taken).coerceAtLeast(0)
                            nextHurtTimer = 0.6f
                            audio.playSfx(SfxType.HIT)
                            audio.vibrate(55L)
                            nextFloats.add(FloatingText(UUID.randomUUID().toString(), "-$taken", px, py - 24f, UiBloodRed))
                        }
                        en = en.copy(
                            telegraphTimer = 0f,
                            attackSwingTimer = 0.24f,
                            animState = EnemyAnimState.ATTACK,
                            attackCooldown = if (en.bossPhase >= 2) 1.35f else 1.95f,
                            hurtFlash = hf,
                            stateTimer = en.stateTimer + dt
                        )
                    }
                } else {
                    en = en.copy(
                        telegraphTimer = tt,
                        animState = EnemyAnimState.ATTACK,
                        attackCooldown = cd,
                        hurtFlash = hf,
                        attackSwingTimer = swingT
                    )
                }
                nextEnemies[i] = en
                continue
            }

            if (distToPlayer <= en.spec.aggroRange) {
                val dir = if (abs(px - en.x) > abs(py - en.y)) {
                    if (px > en.x) Direction.RIGHT else Direction.LEFT
                } else {
                    if (py > en.y) Direction.DOWN else Direction.UP
                }
                if (distToPlayer <= en.spec.attackRange) {
                    if (cd <= 0f) {
                        val windup = when {
                            en.spec.isBoss -> 0.72f
                            en.spec.attackRange > 100f -> 0.45f
                            else -> 0.48f
                        }
                        en = en.copy(
                            facing = dir,
                            animState = EnemyAnimState.ATTACK,
                            stateTimer = 0f,
                            telegraphTimer = windup,
                            telegraphMax = windup,
                            telegraphX = px,
                            telegraphY = py,
                            hurtFlash = hf,
                            attackSwingTimer = 0f
                        )
                    } else {
                        val nextAnim = if (hf > 0f) EnemyAnimState.HIT else if (swingT > 0f) EnemyAnimState.ATTACK else EnemyAnimState.IDLE
                        en = en.copy(
                            facing = dir,
                            animState = nextAnim,
                            attackCooldown = cd,
                            hurtFlash = hf,
                            attackSwingTimer = swingT,
                            stateTimer = en.stateTimer + dt
                        )
                    }
                } else {
                    val stepX = ((px - en.x) / distToPlayer) * en.spec.speed * dt
                    val stepY = ((py - en.y) / distToPlayer) * en.spec.speed * dt
                    var nx = en.x; var ny = en.y
                    if (!collidesWithGrid(activeW, activeH, activeTiles, nx + stepX, ny)) nx += stepX
                    if (!collidesWithGrid(activeW, activeH, activeTiles, nx, ny + stepY)) ny += stepY
                    val nextAnim = if (hf > 0f) EnemyAnimState.HIT else if (swingT > 0f) EnemyAnimState.ATTACK else EnemyAnimState.WALK
                    en = en.copy(
                        x = nx,
                        y = ny,
                        facing = dir,
                        animState = nextAnim,
                        attackCooldown = cd,
                        hurtFlash = hf,
                        attackSwingTimer = swingT,
                        stateTimer = en.stateTimer + dt
                    )
                }
            } else {
                val nextAnim = if (hf > 0f) EnemyAnimState.HIT else if (swingT > 0f) EnemyAnimState.ATTACK else EnemyAnimState.IDLE
                en = en.copy(
                    animState = nextAnim,
                    attackCooldown = cd,
                    hurtFlash = hf,
                    attackSwingTimer = swingT,
                    stateTimer = en.stateTimer + dt * 0.6f
                )
            }
            nextEnemies[i] = en
        }
        } // end if (interior == null)

        // Level Up check
        var xpReq = nextLevel * 100
        while (nextXp >= xpReq) {
            nextXp -= xpReq
            nextLevel++
            nextSp += 2
            xpReq = nextLevel * 100
            audio.playSfx(SfxType.LEVEL_UP)
            nextVfx.add(ActiveVfx(UUID.randomUUID().toString(), "level_up", px, py, duration = 0.9f))
            nextFloats.add(FloatingText(UUID.randomUUID().toString(), "LEVEL UP! Lv.$nextLevel", px, py - 38f, UiGold))
            nextHp = stats.maxHp + 20
            nextMp = stats.maxMp + 10
        }

        // Auto-Attack if enabled in Settings (outdoors only)
        if (interior == null && s.settings.autoAttack && autoAttackCooldown <= 0f) {
            val hasTarget = nextEnemies.any { !it.isDead && hypot(it.x - px, it.y - py) <= 95f }
            if (hasTarget) {
                autoAttackCooldown = 0.55f
                viewModelScope.launch { triggerBasicAttack() }
            }
        }

        // LAN sync every ~90ms
        lanSyncAccum += dt
        if (lanSyncAccum >= 0.09f) {
            lanSyncAccum = 0f
            lan.sendPlayerState(
                s.heroName,
                s.path,
                s.skin,
                s.hair,
                s.currentZone,
                px,
                py,
                facing,
                anim,
                s.appearance
            )
        }

        // Dynamic Camera (smooth frame-rate-independent lerp, clamped strictly to active map bounds)
        val (targetCamX, targetCamY) = clampCameraForDimensions(
            px - s.viewportWorldW / 2f,
            py - s.viewportWorldH / 2f,
            activeW,
            activeH,
            s.viewportWorldW,
            s.viewportWorldH
        )
        val camAlpha = (1f - exp(-9.0f * dt)).coerceIn(0.05f, 1f)
        val lerpedCamX = s.cameraX + (targetCamX - s.cameraX) * camAlpha
        val lerpedCamY = s.cameraY + (targetCamY - s.cameraY) * camAlpha
        val (nextCamX, nextCamY) = clampCameraForDimensions(
            lerpedCamX,
            lerpedCamY,
            activeW,
            activeH,
            s.viewportWorldW,
            s.viewportWorldH
        )
        val nextShake = if (s.settings.effectQuality == EffectQuality.LOW) 0f
        else (s.cameraShake - dt * 16f).coerceAtLeast(0f)

        // Check Endless Dungeon Floor Clear (unlock stairs & update highest floor record)
        var nextFloorCleared = s.dungeonFloorCleared
        var nextHighestFloor = s.highestDungeonFloor
        if (interior == null &&
            s.currentZone == ZoneId.ENDLESS_DUNGEON &&
            !nextFloorCleared &&
            nextEnemies.isNotEmpty() &&
            nextEnemies.all { it.isDead }
        ) {
            nextFloorCleared = true
            nextHighestFloor = maxOf(nextHighestFloor, s.currentDungeonFloor)
            val floorClearBonus = s.currentDungeonFloor * 25
            nextGold += floorClearBonus
            audio.playSfx(SfxType.LEVEL_UP)
            val clearMsg = if (s.settings.language == AppLanguage.ID) {
                "LANTAI ${s.currentDungeonFloor} BERSIH! +${floorClearBonus}G"
            } else {
                "FLOOR ${s.currentDungeonFloor} CLEARED! +${floorClearBonus}G"
            }
            nextFloats.add(FloatingText(UUID.randomUUID().toString(), clearMsg, px, py - 46f, UiGold))
        }

        // Game Over check
        val nextModal = if (nextHp <= 0) ActiveModal.GAME_OVER else s.activeModal
        val nextWorldTime = WorldTimeHelper.advanceTime(s.worldTimeSeconds, dt)

        _uiState.value = s.copy(
            level = nextLevel,
            xp = nextXp,
            xpToNext = xpReq,
            skillPoints = nextSp,
            gold = nextGold,
            hp = nextHp,
            mp = nextMp,
            sta = nextSta,
            buffTimer = nextBuff,
            dodgeTimer = nextDodge,
            hurtInvulnTimer = nextHurtTimer,
            playerX = px,
            playerY = py,
            facing = facing,
            animState = anim,
            animTimer = animTimer,
            zoneBannerText = if (nextBannerTimer > 0f) s.zoneBannerText else null,
            zoneBannerTimer = nextBannerTimer,
            enemies = nextEnemies,
            vfxList = nextVfx,
            particles = nextParticles.takeLast(ParticleEmitter.maxActiveParticles(s.settings.effectQuality)),
            projectiles = nextProjectiles,
            floatingTexts = nextFloats,
            inventory = nextInv,
            quests = nextQuests,
            skillCooldowns = nextCooldowns,
            nearbyInteractPrompt = interactPrompt,
            fps = currentFps,
            activeModal = nextModal,
            tickCounter = s.tickCounter + 1,
            cameraX = nextCamX,
            cameraY = nextCamY,
            cameraShake = nextShake,
            worldTimeSeconds = nextWorldTime,
            dungeonFloorCleared = nextFloorCleared,
            highestDungeonFloor = nextHighestFloor
        )

        autoSaveAccum += dt
        if (autoSaveAccum >= 20f) {
            autoSaveAccum = 0f
            saveProgress()
        }
    }

    fun triggerBasicAttack() {
        val s = _uiState.value
        if (s.activeModal != ActiveModal.NONE || s.horseTravel != null || attackCooldown > 0f) return
        attackCooldown = s.path.attackCooldownSec
        val stats = s.computeStats()
        val vfxList = s.vfxList.toMutableList()
        val particles = s.particles.toMutableList()
        val floats = s.floatingTexts.toMutableList()
        val inv = s.inventory.toMutableList()
        val quests = s.quests.toMutableMap()
        val enemies = s.enemies.toMutableList()
        val projs = s.projectiles.toMutableList()

        val (dx, dy) = dirVector(s.facing)
        var xpGain = 0; var goldGain = 0
        val equippedWeapon = GameCatalog.getItem(s.equipment.weaponId ?: "")
        val weaponEl = equippedWeapon?.element ?: ElementType.PHYSICAL
        val isRangedAttack = s.path.isRanged || equippedWeapon?.id?.contains("bow") == true

        if (isRangedAttack) {
            audio.playSfx(SfxType.FIREBALL)
            val castEl = if (s.path == HeroPath.MAGIC) {
                if (weaponEl == ElementType.PHYSICAL) ElementType.FIRE else weaponEl
            } else ElementType.WIND
            val spawnX = s.playerX + dx * 16f
            val spawnY = s.playerY + dy * 16f
            val projDmg = if (s.path == HeroPath.MAGIC) {
                (stats.mag * 1.15f + stats.atk * 0.4f).toInt()
            } else {
                (stats.atk * 1.18f + stats.mag * 0.3f).toInt()
            }
            projs.add(
                Projectile(
                    UUID.randomUUID().toString(), true,
                    castEl,
                    spawnX, spawnY,
                    dx * 340f, dy * 340f,
                    damage = projDmg
                )
            )
            particles.addAll(ParticleEmitter.emitAttackParticles(castEl, spawnX, spawnY, s.facing, isSkill = false, quality = s.settings.effectQuality))
            _uiState.update {
                it.copy(
                    animState = PlayerAnimState.CAST,
                    animTimer = 0f,
                    particles = particles.takeLast(ParticleEmitter.maxActiveParticles(s.settings.effectQuality)),
                    projectiles = projs
                )
            }
        } else {
            audio.playSfx(SfxType.SLASH)
            val hitX = s.playerX + dx * 28f
            val hitY = s.playerY + dy * 28f
            vfxList.add(ActiveVfx(UUID.randomUUID().toString(), "slash", hitX, hitY, s.facing, duration = 0.28f))
            particles.addAll(ParticleEmitter.emitAttackParticles(weaponEl, hitX, hitY, s.facing, isSkill = false, quality = s.settings.effectQuality))

            val hitAny = s.currentInteriorId == null && enemies.indices.any { idx ->
                val en = enemies[idx]
                !en.isDead && hypot(en.x - hitX, en.y - hitY) <= (44f + en.spec.widthPx * 0.35f)
            }
            if (s.currentInteriorId == null) {
                for (i in enemies.indices) {
                    val en = enemies[i]
                    if (en.isDead) continue
                    val range = 44f + (en.spec.widthPx * 0.35f)
                    if (hypot(en.x - hitX, en.y - hitY) <= range) {
                        val crit = Random.nextFloat() < stats.critChance
                        val dmg = ((stats.atk * 1.15f) * (if (crit) 1.6f else 1f)).toInt()
            if (lanIsClient) {
                lan.sendEnemyAttack(en.uid, dmg)
                continue
            }
                        val rem = (en.hp - dmg).coerceAtLeast(0)
                        audio.playSfx(SfxType.HIT)
                        audio.vibrate(25L)
                        particles.addAll(ParticleEmitter.emitHitImpact(weaponEl, en.x, en.y, crit, s.settings.effectQuality))
                        floats.add(FloatingText(UUID.randomUUID().toString(), if (crit) "$dmg!" else "$dmg", en.x, en.y - 24f, if (crit) FireLight else UiWhite))
                        if (s.path == HeroPath.BANDIT && Random.nextFloat() < 0.45f) {
                            val stolen = Random.nextInt(3, 8)
                            goldGain += stolen
                            floats.add(FloatingText(UUID.randomUUID().toString(), "+${stolen}G", en.x, en.y - 38f, UiGold))
                        }
                        if (rem == 0) {
                            enemies[i] = en.copy(
                                hp = 0,
                                isDead = true,
                                respawnTimer = if (en.spec.isBoss) 35f else 12f,
                                animState = EnemyAnimState.HIT,
                                telegraphTimer = 0f,
                                attackSwingTimer = 0f
                            )
                            val rw = handleEnemyDefeated(
                                en.spec, inv, quests, floats, en.x, en.y, s.settings.language,
                                dungeonFloor = if (s.currentZone == ZoneId.ENDLESS_DUNGEON) s.currentDungeonFloor else 0
                            )
                            xpGain += rw.first
                            goldGain += if (s.path == HeroPath.BANDIT) (rw.second * 1.2f).toInt() else rw.second
                        } else {
                            val phase = computeBossPhase(en.spec, rem, en.maxHp, en.bossPhase)
                            enemies[i] = en.copy(
                                hp = rem,
                                hurtFlash = 0.18f,
                                bossPhase = phase,
                                animState = if (en.telegraphTimer > 0f) EnemyAnimState.ATTACK else EnemyAnimState.HIT
                            )
                        }
                    }
                }
            }
            val shakeAmt = if (!hitAny) 0f else when (s.settings.effectQuality) {
                EffectQuality.HIGH, EffectQuality.VERY_HIGH -> 2.8f
                EffectQuality.MEDIUM -> 1.4f
                EffectQuality.LOW -> 0f
            }

            _uiState.update {
                it.copy(
                    animState = PlayerAnimState.ATTACK,
                    animTimer = 0f,
                    enemies = enemies,
                    vfxList = vfxList,
                    particles = particles.takeLast(ParticleEmitter.maxActiveParticles(s.settings.effectQuality)),
                    floatingTexts = floats,
                    inventory = inv,
                    quests = quests,
                    xp = it.xp + xpGain,
                    gold = it.gold + goldGain,
                    cameraShake = max(it.cameraShake, shakeAmt)
                )
            }
        }
    }

    fun triggerDodge() {
        val s = _uiState.value
        if (s.activeModal != ActiveModal.NONE || s.dodgeTimer > 0f || s.sta < 20) return
        audio.playSfx(SfxType.DODGE)
        audio.vibrate(20L)
        val vfx = s.vfxList + ActiveVfx(UUID.randomUUID().toString(), "dodge_dust", s.playerX, s.playerY, s.facing, duration = 0.35f)
        val particles = (s.particles + ParticleEmitter.emitDodgeDust(s.playerX, s.playerY, s.facing, s.settings.effectQuality))
            .takeLast(ParticleEmitter.maxActiveParticles(s.settings.effectQuality))
        _uiState.update {
            it.copy(sta = it.sta - 20, dodgeTimer = 0.28f, vfxList = vfx, particles = particles)
        }
    }

    fun triggerSkillSlot(slotIndex: Int) {
        val s = _uiState.value
        if (s.activeModal != ActiveModal.NONE) return
        val skillId = s.equippedSkills.getOrNull(slotIndex) ?: return
        val skill = GameCatalog.skillMap[skillId] ?: return
        if (skill.isPassive) return
        val cd = s.skillCooldowns[skillId] ?: 0f
        if (cd > 0f || s.mp < skill.mpCost) return

        val stats = s.computeStats()
        var nextHp = s.hp
        var nextBuff = s.buffTimer
        val vfxList = s.vfxList.toMutableList()
        val particles = s.particles.toMutableList()
        val floats = s.floatingTexts.toMutableList()
        val projs = s.projectiles.toMutableList()
        val enemies = s.enemies.toMutableList()
        val inv = s.inventory.toMutableList()
        val quests = s.quests.toMutableMap()
        var xpGain = 0; var goldGain = 0

        if (skill.healAmount > 0) {
            val heal = skill.healAmount + (stats.mag * 0.6f).toInt()
            nextHp = (nextHp + heal).coerceAtMost(stats.maxHp)
            audio.playSfx(SfxType.HEAL)
            vfxList.add(ActiveVfx(UUID.randomUUID().toString(), "heal", s.playerX, s.playerY, duration = 0.7f))
            particles.addAll(ParticleEmitter.emitHealOrBuffParticles(true, s.playerX, s.playerY, s.settings.effectQuality))
            floats.add(FloatingText(UUID.randomUUID().toString(), "+$heal HP", s.playerX, s.playerY - 26f, WindLight))
        }
        if (skill.buffDurationSec > 0f) {
            nextBuff = skill.buffDurationSec
            audio.playSfx(SfxType.LEVEL_UP)
            vfxList.add(ActiveVfx(UUID.randomUUID().toString(), "buff", s.playerX, s.playerY, duration = 0.65f))
            particles.addAll(ParticleEmitter.emitHealOrBuffParticles(false, s.playerX, s.playerY, s.settings.effectQuality))
        }

        if (skill.powerMultiplier > 0f) {
            val basePower = if (skill.id.startsWith("mg_")) stats.mag else (stats.atk + stats.mag * 0.4f).toInt()
            val dmg = (basePower * skill.powerMultiplier).toInt()
            val (dx, dy) = dirVector(s.facing)
            if (skill.id == "mg_fireball" || skill.id == "mg_gale_blade" || skill.id == "ar_pierce_shot") {
                audio.playSfx(SfxType.FIREBALL)
                val spawnX = s.playerX + dx * 16f
                val spawnY = s.playerY + dy * 16f
                projs.add(Projectile(UUID.randomUUID().toString(), true, skill.element, spawnX, spawnY, dx * 360f, dy * 360f, dmg))
                particles.addAll(ParticleEmitter.emitAttackParticles(skill.element, spawnX, spawnY, s.facing, isSkill = true, quality = s.settings.effectQuality))
            } else {
                audio.playSfx(SfxType.SLASH)
                val vfxType = when (skill.element) {
                    ElementType.FIRE -> "fire_burst"
                    ElementType.WATER -> "water_burst"
                    ElementType.WIND -> "wind_vortex"
                    ElementType.EARTH -> "earth_shatter"
                    ElementType.LIGHTNING -> "lightning"
                    ElementType.DARK -> "dark_nova"
                    ElementType.HOLY -> "holy_ray"
                    ElementType.PHYSICAL -> "slash"
                }
                val burstX = s.playerX + dx * 22f
                val burstY = s.playerY + dy * 22f
                vfxList.add(ActiveVfx(UUID.randomUUID().toString(), vfxType, burstX, burstY, s.facing, duration = 0.72f))
                particles.addAll(ParticleEmitter.emitAttackParticles(skill.element, burstX, burstY, s.facing, isSkill = true, quality = s.settings.effectQuality))
                if (s.currentInteriorId == null) {
                    for (i in enemies.indices) {
                        val en = enemies[i]
                        if (en.isDead) continue
                        if (hypot(en.x - s.playerX, en.y - s.playerY) <= 135f) {
                                                        if (lanIsClient) {
                                lan.sendEnemyAttack(en.uid, dmg)
                                continue
                            }
val rem = (en.hp - dmg).coerceAtLeast(0)
                            particles.addAll(ParticleEmitter.emitHitImpact(skill.element, en.x, en.y, true, s.settings.effectQuality))
                            floats.add(FloatingText(UUID.randomUUID().toString(), "$dmg!", en.x, en.y - 26f, skill.element.light))
                            if (skill.id == "bd_pilfer_strike") {
                                goldGain += 15
                                floats.add(FloatingText(UUID.randomUUID().toString(), "+15G", en.x, en.y - 42f, UiGold))
                            }
                            if (rem == 0) {
                                enemies[i] = en.copy(
                                    hp = 0,
                                    isDead = true,
                                    respawnTimer = if (en.spec.isBoss) 35f else 12f,
                                    animState = EnemyAnimState.HIT,
                                    telegraphTimer = 0f,
                                    attackSwingTimer = 0f
                                )
                                val rw = handleEnemyDefeated(
                                    en.spec, inv, quests, floats, en.x, en.y, s.settings.language,
                                    dungeonFloor = if (s.currentZone == ZoneId.ENDLESS_DUNGEON) s.currentDungeonFloor else 0
                                )
                                xpGain += rw.first
                                goldGain += if (s.path == HeroPath.BANDIT) (rw.second * 1.2f).toInt() else rw.second
                            } else {
                                enemies[i] = en.copy(
                                    hp = rem,
                                    hurtFlash = 0.2f,
                                    bossPhase = computeBossPhase(en.spec, rem, en.maxHp, en.bossPhase),
                                    animState = if (en.telegraphTimer > 0f) EnemyAnimState.ATTACK else EnemyAnimState.HIT
                                )
                            }
                        }
                    }
                }
            }
        }

        val skillShake = when (s.settings.effectQuality) {
            EffectQuality.HIGH, EffectQuality.VERY_HIGH -> if (skill.powerMultiplier > 0f) 3.8f else 0f
            EffectQuality.MEDIUM -> if (skill.powerMultiplier > 0f) 1.8f else 0f
            EffectQuality.LOW -> 0f
        }
        val updatedCooldowns = s.skillCooldowns.toMutableMap().apply { put(skillId, skill.cooldownSec) }
        _uiState.update {
            it.copy(
                hp = nextHp,
                mp = it.mp - skill.mpCost,
                buffTimer = nextBuff,
                animState = PlayerAnimState.CAST,
                animTimer = 0f,
                skillCooldowns = updatedCooldowns,
                vfxList = vfxList,
                particles = particles.takeLast(ParticleEmitter.maxActiveParticles(s.settings.effectQuality)),
                floatingTexts = floats,
                projectiles = projs,
                enemies = enemies,
                inventory = inv,
                quests = quests,
                xp = it.xp + xpGain,
                gold = it.gold + goldGain,
                cameraShake = max(it.cameraShake, skillShake)
            )
        }
    }

    fun useQuickPotion() {
        val s = _uiState.value
        val potion = s.inventory.firstOrNull { it.itemId == "health_potion" || it.itemId == "elixir" || it.itemId == "grilled_meat" || it.itemId == "bread" }
            ?: return
        useInventoryItem(potion.itemId)
    }

    fun interactWithWorld() {
        if (isTransitioning) return
        val s = _uiState.value
        val zoneMap = GameCatalog.zones[s.currentZone] ?: return
        val interior = s.activeInterior()

        // 1. Check NPCs matching indoor/outdoor context and current TimePhase schedule
        val phase = s.currentTimePhase()
        val npc = GameCatalog.npcs.firstOrNull {
            val matchesContext = if (interior != null) {
                it.interiorId == interior.buildingId
            } else {
                it.zoneId == s.currentZone && it.interiorId == null
            }
            matchesContext && it.isAvailableAt(phase) &&
                hypot(it.tileX * 32f + 16f - s.playerX, it.tileY * 32f + 16f - s.playerY) <= 58f
        }
        if (npc != null) {
            audio.playSfx(SfxType.CLICK)
            val qId = npc.questId
            val qp = if (qId != null) s.quests[qId] else null
            val qData = if (qId != null) GameCatalog.questMap[qId] else null
            if (qp != null && qData != null && qp.accepted && !qp.completed && qp.kills >= qData.targetCount) {
                completeQuest(qData)
            }
            val latest = _uiState.value
            val tree = StoryCatalog.dialogueTrees[npc.id]
            val startNodeId = tree?.entryResolver?.invoke(latest.storyFlags, latest.quests)
            _uiState.update {
                it.copy(
                    activeModal = ActiveModal.DIALOGUE,
                    activeNpc = npc,
                    dialoguePage = 0,
                    currentDialogueNodeId = startNodeId
                )
            }
            return
        }

        // 2. Check Chests (indoor or outdoor)
        val activeChests = interior?.chests ?: zoneMap.chests
        val chest = activeChests.firstOrNull {
            it.id !in s.openedChests && hypot(it.tileX * 32f + 16f - s.playerX, it.tileY * 32f + 16f - s.playerY) <= 52f
        }
        if (chest != null) {
            audio.playSfx(SfxType.CHEST)
            val inv = addItemToInventory(s.inventory, chest.rewardItemId, 1)
            val itemName = GameCatalog.getItem(chest.rewardItemId)?.name(s.settings.language) ?: chest.rewardItemId
            val floats = s.floatingTexts + FloatingText(UUID.randomUUID().toString(), "+$itemName +${chest.rewardGold}G", chest.tileX * 32f + 16f, chest.tileY * 32f, UiGold)
            val vfx = s.vfxList + ActiveVfx(UUID.randomUUID().toString(), "buff", chest.tileX * 32f + 16f, chest.tileY * 32f + 16f, duration = 0.6f)
            _uiState.update {
                it.copy(
                    openedChests = it.openedChests + chest.id,
                    inventory = inv,
                    gold = it.gold + chest.rewardGold,
                    floatingTexts = floats,
                    vfxList = vfx
                )
            }
            saveProgress()
            return
        }

        // 3. If inside a building, check Exit Door (always at entrance)
        if (interior != null) {
            if (hypot(interior.exitTileX * 32f + 16f - s.playerX, interior.exitTileY * 32f + 16f - s.playerY) <= 54f) {
                exitBuilding()
            }
            return
        }

        // 4. Check Enterable Building Doors
        val door = zoneMap.doors.firstOrNull {
            hypot(it.tileX * 32f + 16f - s.playerX, it.tileY * 32f + 16f - s.playerY) <= 52f
        }
        if (door != null) {
            enterBuilding(door)
            return
        }

        // 5. Check Endless Dungeon East Ascent Stairs (when inside ENDLESS_DUNGEON)
        if (s.currentZone == ZoneId.ENDLESS_DUNGEON &&
            hypot(31 * 32f + 16f - s.playerX, 11 * 32f + 16f - s.playerY) <= 52f
        ) {
            if (s.dungeonFloorCleared || s.enemies.all { it.isDead }) {
                advanceDungeonFloor()
            } else {
                val msg = if (s.settings.language == AppLanguage.ID) "Kalahkan semua monster!" else "Defeat all monsters first!"
                _uiState.update {
                    it.copy(floatingTexts = it.floatingTexts + FloatingText(UUID.randomUUID().toString(), msg, s.playerX, s.playerY - 34f, FireLight))
                }
            }
            return
        }

        // 6. Check Grand Gate Portals (with 0.3s black fade)
        val portal = zoneMap.portals.firstOrNull {
            hypot(it.tileX * 32f + 16f - s.playerX, it.tileY * 32f + 16f - s.playerY) <= 52f
        }
        if (portal != null) {
            when {
                portal.targetZone == ZoneId.ENDLESS_DUNGEON -> enterEndlessDungeon(fromSavedFloor = true)
                s.currentZone == ZoneId.ENDLESS_DUNGEON -> exitEndlessDungeon()
                else -> runFadeTransition {
                    travelToZone(portal.targetZone, portal.targetTileX * 32f + 16f, portal.targetTileY * 32f + 16f)
                }
            }
        }
    }

    private fun runFadeTransition(onMidpoint: () -> Unit) {
        if (isTransitioning) return
        isTransitioning = true
        tapTargetX = null
        tapTargetY = null
        viewModelScope.launch {
            try {
                val steps = 6
                for (i in 1..steps) {
                    _uiState.update { it.copy(transitionFadeAlpha = i / steps.toFloat()) }
                    delay(25L) // 150ms fade to black
                }
                onMidpoint()
                for (i in (steps - 1) downTo 0) {
                    _uiState.update { it.copy(transitionFadeAlpha = i / steps.toFloat()) }
                    delay(25L) // 150ms fade in -> 0.3s total
                }
            } finally {
                _uiState.update { it.copy(transitionFadeAlpha = 0f) }
                isTransitioning = false
            }
        }
    }

    fun enterBuilding(door: BuildingDoor) {
        val interior = GameCatalog.interiors[door.buildingId] ?: return
        val s = _uiState.value
        val zoneMap = GameCatalog.zones[s.currentZone]
        audio.playSfx(SfxType.CLICK)
        val candidateOutX = door.tileX * 32f + 16f
        val candidateOutY = (door.tileY + 1) * 32f + 16f
        val safeOut = zoneMap != null && !collidesWithGrid(zoneMap.width, zoneMap.height, zoneMap.tiles, candidateOutX, candidateOutY)
        val outX = if (safeOut) candidateOutX else s.playerX
        val outY = if (safeOut) candidateOutY else s.playerY

        runFadeTransition {
            val cur = _uiState.value
            val spawnX = interior.spawnTileX * 32f + 16f
            val spawnY = interior.spawnTileY * 32f + 16f
            val (camX, camY) = clampCameraForDimensions(
                spawnX - cur.viewportWorldW / 2f,
                spawnY - cur.viewportWorldH / 2f,
                interior.width,
                interior.height,
                cur.viewportWorldW,
                cur.viewportWorldH
            )
            _uiState.update {
                it.copy(
                    currentInteriorId = interior.buildingId,
                    returnOutdoorX = outX,
                    returnOutdoorY = outY,
                    playerX = spawnX,
                    playerY = spawnY,
                    facing = Direction.UP,
                    animState = PlayerAnimState.IDLE,
                    cameraX = camX,
                    cameraY = camY,
                    projectiles = emptyList(),
                    zoneBannerText = interior.name(it.settings.language),
                    zoneBannerTimer = 1.6f,
                    nearbyInteractPrompt = null
                )
            }
        }
    }

    fun exitBuilding() {
        val s = _uiState.value
        if (s.currentInteriorId == null) return
        audio.playSfx(SfxType.CLICK)
        runFadeTransition {
            val cur = _uiState.value
            val outX = cur.returnOutdoorX
            val outY = cur.returnOutdoorY
            val (camX, camY) = clampCamera(
                outX - cur.viewportWorldW / 2f,
                outY - cur.viewportWorldH / 2f,
                cur.currentZone,
                cur.viewportWorldW,
                cur.viewportWorldH
            )
            _uiState.update {
                it.copy(
                    currentInteriorId = null,
                    playerX = outX,
                    playerY = outY,
                    facing = Direction.DOWN,
                    animState = PlayerAnimState.IDLE,
                    cameraX = camX,
                    cameraY = camY,
                    projectiles = emptyList(),
                    zoneBannerText = cur.currentZone.title(it.settings.language),
                    zoneBannerTimer = 1.5f,
                    nearbyInteractPrompt = null
                )
            }
        }
    }

    fun startDerenHorseTravel(dest: DerenDestination) {
        val s = _uiState.value
        if (isTransitioning || s.horseTravel != null) return
        audio.playSfx(SfxType.DODGE)
        tapTargetX = null
        tapTargetY = null
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.NONE,
                activeNpc = null,
                dialoguePage = 0,
                horseTravel = HorseTravelState(
                    fromZone = it.currentZone,
                    toZone = dest.zoneId,
                    targetTileX = dest.spawnTileX,
                    targetTileY = dest.spawnTileY,
                    durationSec = dest.durationSec.coerceIn(5.0f, 10.0f),
                    elapsedSec = 0f
                )
            )
        }
    }

    fun travelToZone(targetZone: ZoneId, spawnX: Float? = null, spawnY: Float? = null) {
        audio.playSfx(SfxType.DODGE)
        val x = spawnX ?: (11 * 32f + 16f)
        val y = spawnY ?: (10 * 32f + 16f)
        val s = _uiState.value
        val lang = s.settings.language
        val (camX, camY) = clampCamera(x - s.viewportWorldW / 2f, y - s.viewportWorldH / 2f, targetZone, s.viewportWorldW, s.viewportWorldH)
        val pendingChapter = StoryQuestHelper.pendingCutsceneChapter(targetZone, s.viewedChapters)
        _uiState.update {
            it.copy(
                currentZone = targetZone,
                currentInteriorId = null,
                playerX = x,
                playerY = y,
                cameraX = camX,
                cameraY = camY,
                enemies = spawnZoneEnemies(targetZone),
                projectiles = emptyList(),
                vfxList = listOf(ActiveVfx(UUID.randomUUID().toString(), "buff", x, y, duration = 0.5f)),
                zoneBannerText = targetZone.title(lang),
                zoneBannerTimer = 2.0f,
                activeModal = if (pendingChapter != null) ActiveModal.CUTSCENE else ActiveModal.NONE,
                activeCutsceneChapter = pendingChapter,
                cutsceneSlideIndex = 0
            )
        }
        saveProgress()
    }

    fun selectDialogueChoice(choice: DialogueChoice) {
        audio.playSfx(SfxType.CLICK)
        _uiState.update { s ->
            val nextFlags = s.storyFlags.toMutableMap()
            if (choice.setFlagKey != null && choice.setFlagValue != null) {
                nextFlags[choice.setFlagKey] = choice.setFlagValue
            }
            val nextQuests = s.quests.toMutableMap()
            if (choice.acceptQuestId != null && nextQuests[choice.acceptQuestId] == null) {
                nextQuests[choice.acceptQuestId] = QuestProgress(choice.acceptQuestId, accepted = true)
            }
            val giftFlag = "_gift_${choice.id}"
            var nextGold = s.gold
            var nextInv = s.inventory
            if (nextFlags[giftFlag] != "1") {
                if (choice.grantGold > 0 || choice.grantItemId != null) {
                    nextFlags[giftFlag] = "1"
                }
                if (choice.grantGold > 0) nextGold += choice.grantGold
                if (choice.grantItemId != null) nextInv = addItemToInventory(nextInv, choice.grantItemId, 1)
            }
            val stayOpen = choice.dungeonAction == null &&
                (choice.nextNodeId != null || choice.openShop || choice.openCrafting)
            s.copy(
                storyFlags = nextFlags,
                quests = nextQuests,
                gold = nextGold,
                inventory = nextInv,
                currentDialogueNodeId = choice.nextNodeId,
                activeModal = if (stayOpen) s.activeModal else ActiveModal.NONE,
                activeNpc = if (stayOpen) s.activeNpc else null,
                dialoguePage = if (stayOpen) s.dialoguePage else 0
            )
        }
        saveProgress()
        when (choice.dungeonAction) {
            EndlessDungeonHelper.ACTION_ENTER_FLOOR_1 -> enterEndlessDungeon(fromSavedFloor = false)
            EndlessDungeonHelper.ACTION_RESUME_FLOOR -> enterEndlessDungeon(fromSavedFloor = true)
        }
    }

    // ==============================================
    // FASE 11: ENDLESS DUNGEON ENTER / ADVANCE / EXIT
    // ==============================================
    fun enterEndlessDungeon(fromSavedFloor: Boolean) {
        val s = _uiState.value
        if (isTransitioning) return
        val returnZone = if (s.currentZone != ZoneId.ENDLESS_DUNGEON) s.currentZone else s.dungeonReturnZone
        val returnX = if (s.currentZone != ZoneId.ENDLESS_DUNGEON) s.playerX else s.dungeonReturnX
        val returnY = if (s.currentZone != ZoneId.ENDLESS_DUNGEON) s.playerY else s.dungeonReturnY
        val targetFloor = if (fromSavedFloor) s.currentDungeonFloor.coerceAtLeast(1) else 1
        val nextHighest = maxOf(s.highestDungeonFloor, targetFloor)

        audio.playSfx(SfxType.DODGE)
        runFadeTransition {
            val cur = _uiState.value
            val spawnX = 4 * 32f + 16f
            val spawnY = 11 * 32f + 16f
            val (camX, camY) = clampCamera(
                spawnX - cur.viewportWorldW / 2f,
                spawnY - cur.viewportWorldH / 2f,
                ZoneId.ENDLESS_DUNGEON,
                cur.viewportWorldW,
                cur.viewportWorldH
            )
            val lang = cur.settings.language
            val banner = if (lang == AppLanguage.ID) "Endless Dungeon • Lantai $targetFloor" else "Endless Dungeon • Floor $targetFloor"
            _uiState.update {
                it.copy(
                    currentZone = ZoneId.ENDLESS_DUNGEON,
                    currentInteriorId = null,
                    playerX = spawnX,
                    playerY = spawnY,
                    cameraX = camX,
                    cameraY = camY,
                    enemies = spawnEndlessDungeonEnemies(targetFloor),
                    projectiles = emptyList(),
                    vfxList = listOf(ActiveVfx(UUID.randomUUID().toString(), "dark_nova", spawnX, spawnY, duration = 0.55f)),
                    currentDungeonFloor = targetFloor,
                    highestDungeonFloor = maxOf(it.highestDungeonFloor, nextHighest),
                    dungeonFloorCleared = false,
                    dungeonReturnZone = returnZone,
                    dungeonReturnX = returnX,
                    dungeonReturnY = returnY,
                    zoneBannerText = banner,
                    zoneBannerTimer = 2.0f,
                    activeModal = ActiveModal.NONE,
                    activeNpc = null,
                    nearbyInteractPrompt = null
                )
            }
            saveProgress()
        }
    }

    fun advanceDungeonFloor() {
        val s = _uiState.value
        if (isTransitioning || s.currentZone != ZoneId.ENDLESS_DUNGEON) return
        val nextFloor = s.currentDungeonFloor + 1
        val nextHighest = maxOf(s.highestDungeonFloor, nextFloor)
        audio.playSfx(SfxType.LEVEL_UP)
        runFadeTransition {
            val cur = _uiState.value
            val spawnX = 4 * 32f + 16f
            val spawnY = 11 * 32f + 16f
            val (camX, camY) = clampCamera(
                spawnX - cur.viewportWorldW / 2f,
                spawnY - cur.viewportWorldH / 2f,
                ZoneId.ENDLESS_DUNGEON,
                cur.viewportWorldW,
                cur.viewportWorldH
            )
            val lang = cur.settings.language
            val banner = if (lang == AppLanguage.ID) "Endless Dungeon • Lantai $nextFloor" else "Endless Dungeon • Floor $nextFloor"
            _uiState.update {
                it.copy(
                    playerX = spawnX,
                    playerY = spawnY,
                    cameraX = camX,
                    cameraY = camY,
                    enemies = spawnEndlessDungeonEnemies(nextFloor),
                    projectiles = emptyList(),
                    vfxList = listOf(ActiveVfx(UUID.randomUUID().toString(), "buff", spawnX, spawnY, duration = 0.55f)),
                    currentDungeonFloor = nextFloor,
                    highestDungeonFloor = maxOf(it.highestDungeonFloor, nextHighest),
                    dungeonFloorCleared = false,
                    zoneBannerText = banner,
                    zoneBannerTimer = 2.0f
                )
            }
            saveProgress()
        }
    }

    fun exitEndlessDungeon() {
        val s = _uiState.value
        if (isTransitioning || s.currentZone != ZoneId.ENDLESS_DUNGEON) return
        val savedResumeFloor = if (s.dungeonFloorCleared) s.currentDungeonFloor + 1 else s.currentDungeonFloor
        val nextHighest = maxOf(s.highestDungeonFloor, savedResumeFloor)
        val targetZone = s.dungeonReturnZone
        val targetX = s.dungeonReturnX
        val targetY = s.dungeonReturnY

        audio.playSfx(SfxType.DODGE)
        runFadeTransition {
            val cur = _uiState.value
            val (camX, camY) = clampCamera(
                targetX - cur.viewportWorldW / 2f,
                targetY - cur.viewportWorldH / 2f,
                targetZone,
                cur.viewportWorldW,
                cur.viewportWorldH
            )
            _uiState.update {
                it.copy(
                    currentZone = targetZone,
                    currentInteriorId = null,
                    playerX = targetX,
                    playerY = targetY,
                    cameraX = camX,
                    cameraY = camY,
                    enemies = spawnZoneEnemies(targetZone),
                    projectiles = emptyList(),
                    vfxList = listOf(ActiveVfx(UUID.randomUUID().toString(), "buff", targetX, targetY, duration = 0.5f)),
                    currentDungeonFloor = savedResumeFloor,
                    highestDungeonFloor = maxOf(it.highestDungeonFloor, nextHighest),
                    dungeonFloorCleared = false,
                    zoneBannerText = targetZone.title(it.settings.language),
                    zoneBannerTimer = 2.0f,
                    nearbyInteractPrompt = null
                )
            }
            saveProgress()
        }
    }

    fun advanceDialogue() {
        val s = _uiState.value
        val npc = s.activeNpc ?: return
        val tree = StoryCatalog.dialogueTrees[npc.id]
        val nodeId = s.currentDialogueNodeId
        if (tree != null && nodeId != null) {
            val node = tree.nodes[nodeId]
            if (node != null && node.choices.isEmpty()) {
                val qId = npc.questId
                if (qId != null && s.quests[qId] == null) {
                    val updated = s.quests.toMutableMap().apply { put(qId, QuestProgress(qId, accepted = true)) }
                    _uiState.update { it.copy(quests = updated) }
                    saveProgress()
                }
                closeModal()
                return
            }
        }

        val pages = npc.dialogue(s.settings.language)
        if (s.dialoguePage + 1 < pages.size) {
            audio.playSfx(SfxType.CLICK)
            _uiState.update { it.copy(dialoguePage = it.dialoguePage + 1) }
        } else {
            // Auto-accept quest if NPC offers one and it's not accepted yet
            val qId = npc.questId
            if (qId != null && s.quests[qId] == null) {
                val updated = s.quests.toMutableMap().apply { put(qId, QuestProgress(qId, accepted = true)) }
                _uiState.update { it.copy(quests = updated) }
                saveProgress()
            }
            closeModal()
        }
    }

    fun advanceCutscene() {
        val s = _uiState.value
        val ch = s.activeCutsceneChapter ?: run {
            closeModal()
            return
        }
        val cutscene = StoryCatalog.chapterCutscenes[ch]
        val total = cutscene?.slides?.size ?: 0
        audio.playSfx(SfxType.CLICK)
        if (s.cutsceneSlideIndex + 1 < total) {
            _uiState.update { it.copy(cutsceneSlideIndex = it.cutsceneSlideIndex + 1) }
        } else {
            skipCutscene()
        }
    }

    fun skipCutscene() {
        audio.playSfx(SfxType.CLICK)
        _uiState.update { s ->
            val nextViewed = if (s.activeCutsceneChapter != null) {
                s.viewedChapters + s.activeCutsceneChapter
            } else s.viewedChapters
            s.copy(
                viewedChapters = nextViewed,
                activeCutsceneChapter = null,
                cutsceneSlideIndex = 0,
                activeModal = ActiveModal.NONE
            )
        }
        saveProgress()
    }

    fun replayChapterCutscene(chapter: Int) {
        if (StoryCatalog.chapterCutscenes[chapter] == null) return
        audio.playSfx(SfxType.CLICK)
        _uiState.update {
            it.copy(
                activeModal = ActiveModal.CUTSCENE,
                activeCutsceneChapter = chapter,
                cutsceneSlideIndex = 0
            )
        }
    }

    fun respawnAtArs() {
        val s = _uiState.value
        val stats = s.computeStats()
        audio.playSfx(SfxType.HEAL)
        val rx = 11 * 32f + 16f
        val ry = 10 * 32f + 16f
        val (camX, camY) = clampCamera(rx - s.viewportWorldW / 2f, ry - s.viewportWorldH / 2f, ZoneId.ARS, s.viewportWorldW, s.viewportWorldH)
        _uiState.update {
            it.copy(
                currentZone = ZoneId.ARS,
                currentInteriorId = null,
                playerX = rx,
                playerY = ry,
                cameraX = camX,
                cameraY = camY,
                hp = stats.maxHp,
                mp = stats.maxMp,
                sta = stats.maxSta,
                enemies = spawnZoneEnemies(ZoneId.ARS),
                projectiles = emptyList(),
                activeModal = ActiveModal.NONE,
                zoneBannerText = ZoneId.ARS.title(it.settings.language),
                zoneBannerTimer = 2.0f
            )
        }
        saveProgress()
    }

    // ==============================================
    // INVENTORY, EQUIPMENT, SKILL TREE, CRAFTING, SHOP
    // ==============================================
    fun useInventoryItem(itemId: String) {
        val s = _uiState.value
        val item = GameCatalog.getItem(itemId) ?: return
        val stats = s.computeStats()
        when (item.category) {
            ItemCategory.CONSUMABLE -> {
                audio.playSfx(SfxType.HEAL)
                val nextHp = (s.hp + item.healHp).coerceAtMost(stats.maxHp)
                val nextMp = (s.mp + item.restoreMp).coerceAtMost(stats.maxMp)
                val nextSta = (s.sta + item.restoreSta).coerceAtMost(stats.maxSta)
                val inv = removeItemFromInventory(s.inventory, itemId, 1)
                val vfx = s.vfxList + ActiveVfx(UUID.randomUUID().toString(), "heal", s.playerX, s.playerY, duration = 0.55f)
                _uiState.update { it.copy(hp = nextHp, mp = nextMp, sta = nextSta, inventory = inv, vfxList = vfx) }
            }
            ItemCategory.WEAPON, ItemCategory.ARMOR, ItemCategory.HELM, ItemCategory.BOOTS, ItemCategory.ACCESSORY -> {
                val targetSlot = when (item.category) {
                    ItemCategory.WEAPON -> EquipSlot.WEAPON
                    ItemCategory.ARMOR -> EquipSlot.ARMOR
                    ItemCategory.HELM -> EquipSlot.HELM
                    ItemCategory.BOOTS -> EquipSlot.BOOTS
                    ItemCategory.ACCESSORY -> if (item.id.contains("amulet") || item.id.contains("charm")) EquipSlot.AMULET else if (s.equipment.ring1Id == null) EquipSlot.RING_1 else EquipSlot.RING_2
                    else -> return
                }
                val prevId = s.equipment.getSlot(targetSlot)
                var inv = removeItemFromInventory(s.inventory, itemId, 1)
                if (prevId != null) inv = addItemToInventory(inv, prevId, 1)
                audio.playSfx(SfxType.CLICK)
                _uiState.update { it.copy(inventory = inv, equipment = it.equipment.withSlot(targetSlot, itemId)) }
                saveProgress()
            }
            else -> {}
        }
    }

    fun sellInventoryItem(itemId: String, quantity: Int = 1): Boolean {
        val item = GameCatalog.getItem(itemId) ?: return false
        val s = _uiState.value
        val result = EconomyHelper.executeSell(
            currentGold = s.gold,
            inventory = s.inventory,
            item = item,
            quantity = quantity
        )
        if (!result.success) return false
        audio.playSfx(SfxType.CHEST)
        _uiState.update { it.copy(inventory = result.inventory, gold = result.gold) }
        saveProgress()
        return true
    }

    fun buyShopItem(npcId: String, itemId: String, quantity: Int = 1): Boolean {
        val item = GameCatalog.getItem(itemId) ?: return false
        val s = _uiState.value
        val availableStock = s.remainingShopStock(npcId, itemId)
        val result = EconomyHelper.executeBuy(
            currentGold = s.gold,
            inventory = s.inventory,
            item = item,
            quantity = quantity,
            availableStock = availableStock
        )
        if (!result.success) return false
        audio.playSfx(SfxType.CHEST)
        _uiState.update { state ->
            val currentNpcStock = state.merchantStock[npcId]?.toMutableMap() ?: mutableMapOf()
            currentNpcStock[itemId] = result.remainingStock
            state.copy(
                gold = result.gold,
                inventory = result.inventory,
                merchantStock = state.merchantStock + (npcId to currentNpcStock)
            )
        }
        saveProgress()
        return true
    }

    fun sortInventory() {
        audio.playSfx(SfxType.CLICK)
        _uiState.update { s ->
            val sorted = s.inventory.sortedWith(
                compareBy<InventoryEntry> { GameCatalog.getItem(it.itemId)?.category?.ordinal ?: 99 }
                    .thenByDescending { GameCatalog.getItem(it.itemId)?.rarity?.ordinal ?: 0 }
                    .thenBy { GameCatalog.getItem(it.itemId)?.nameEn ?: it.itemId }
            )
            s.copy(inventory = sorted)
        }
    }

    fun unlockSkill(skillId: String) {
        val s = _uiState.value
        val node = GameCatalog.skillMap[skillId] ?: return
        if (skillId in s.unlockedSkills || s.skillPoints < 1) return
        if (!node.prereqIds.all { it in s.unlockedSkills }) return
        audio.playSfx(SfxType.LEVEL_UP)
        val nextUnlocked = s.unlockedSkills + skillId
        // Auto-equip to first empty active HUD slot if active skill
        val nextEquipped = s.equippedSkills.toMutableList()
        if (!node.isPassive && skillId !in nextEquipped) {
            val emptyIdx = nextEquipped.indexOfFirst { it == null }
            if (emptyIdx >= 0) nextEquipped[emptyIdx] = skillId
        }
        _uiState.update {
            it.copy(
                skillPoints = it.skillPoints - 1,
                unlockedSkills = nextUnlocked,
                equippedSkills = nextEquipped
            )
        }
        saveProgress()
    }

    fun assignSkillToHudSlot(skillId: String, slotIndex: Int) {
        if (slotIndex !in 0..3) return
        val s = _uiState.value
        val node = GameCatalog.skillMap[skillId] ?: return
        if (skillId !in s.unlockedSkills || node.isPassive) return
        audio.playSfx(SfxType.CLICK)
        val next = s.equippedSkills.toMutableList()
        for (i in next.indices) {
            if (next[i] == skillId) next[i] = null
        }
        next[slotIndex] = skillId
        _uiState.update { it.copy(equippedSkills = next) }
        saveProgress()
    }

    fun craftRecipe(recipe: CraftingRecipe) {
        val s = _uiState.value
        if (s.gold < recipe.goldCost) return
        val hasAll = recipe.ingredients.all { req ->
            (s.inventory.firstOrNull { it.itemId == req.itemId }?.quantity ?: 0) >= req.count
        }
        if (!hasAll) return
        var inv = s.inventory
        recipe.ingredients.forEach { req ->
            inv = removeItemFromInventory(inv, req.itemId, req.count)
        }
        inv = addItemToInventory(inv, recipe.outputItemId, recipe.outputCount)
        audio.playSfx(SfxType.LEVEL_UP)
        _uiState.update {
            it.copy(
                gold = it.gold - recipe.goldCost,
                inventory = inv
            )
        }
        saveProgress()
    }

    // ==============================================
    // HELPERS
    // ==============================================
    private fun completeQuest(q: QuestData) {
        audio.playSfx(SfxType.LEVEL_UP)
        _uiState.update { s ->
            val reward = StoryQuestHelper.effectiveQuestRewards(q, s.storyFlags)
            val nextQ = s.quests.toMutableMap().apply {
                put(q.id, QuestProgress(q.id, accepted = true, kills = q.targetCount, completed = true))
            }
            var nextInv = if (reward.itemId != null) addItemToInventory(s.inventory, reward.itemId, 1) else s.inventory
            if (reward.bonusItemId != null) {
                nextInv = addItemToInventory(nextInv, reward.bonusItemId, 1)
            }
            val floats = s.floatingTexts + FloatingText(UUID.randomUUID().toString(), "QUEST CLEAR! +${reward.gold}G", s.playerX, s.playerY - 36f, UiGold)
            s.copy(
                quests = nextQ,
                inventory = nextInv,
                gold = s.gold + reward.gold,
                xp = s.xp + reward.xp,
                floatingTexts = floats
            )
        }
        saveProgress()
    }

    private fun handleEnemyDefeated(
        spec: MonsterSpec,
        inv: MutableList<InventoryEntry>,
        quests: MutableMap<String, QuestProgress>,
        floats: MutableList<FloatingText>,
        x: Float,
        y: Float,
        lang: AppLanguage,
        dungeonFloor: Int = 0
    ): Pair<Int, Int> {
        // Standard drop item
        if (spec.dropItemIds.isNotEmpty() && Random.nextFloat() < (if (spec.isBoss) 1.0f else 0.72f)) {
            val dropId = spec.dropItemIds[Random.nextInt(spec.dropItemIds.size)]
            val updated = addItemToInventory(inv, dropId, 1)
            inv.clear()
            inv.addAll(updated)
            val itemName = GameCatalog.getItem(dropId)?.name(lang) ?: dropId
            floats.add(FloatingText(UUID.randomUUID().toString(), "+$itemName", x, y - 38f, RarityRare))
        }
        // Endless Dungeon scaling rare/epic/legendary bonus drop
        if (dungeonFloor > 0) {
            val bonusDropId = EndlessDungeonHelper.rollBonusRareDrop(
                floor = dungeonFloor,
                rollFloat = Random.nextFloat(),
                pickFloat = Random.nextFloat()
            )
            if (bonusDropId != null) {
                val updated = addItemToInventory(inv, bonusDropId, 1)
                inv.clear()
                inv.addAll(updated)
                val item = GameCatalog.getItem(bonusDropId)
                val bonusName = item?.name(lang) ?: bonusDropId
                val color = item?.rarity?.color ?: RarityEpic
                floats.add(FloatingText(UUID.randomUUID().toString(), "+$bonusName!", x, y - 54f, color))
            }
        }
        // Update active quests
        quests.keys.toList().forEach { qid ->
            val qp = quests[qid] ?: return@forEach
            val qd = GameCatalog.questMap[qid] ?: return@forEach
            if (qp.accepted && !qp.completed && qd.targetMonsterId == spec.id) {
                quests[qid] = qp.copy(kills = (qp.kills + 1).coerceAtMost(qd.targetCount))
            }
        }
        return spec.xpReward to spec.goldReward
    }

    private fun computeBossPhase(spec: MonsterSpec, hp: Int, maxHp: Int, currentPhase: Int): Int {
        if (!spec.isBoss) return 1
        val ratio = hp.toFloat() / maxHp.coerceAtLeast(1)
        return when {
            ratio <= 0.35f -> 3
            ratio <= 0.70f -> 2
            else -> currentPhase
        }
    }

    private fun spawnZoneEnemies(zoneId: ZoneId): List<ActiveEnemy> {
        if (lanIsClient) return emptyList()
        val map = GameCatalog.zones[zoneId] ?: return emptyList()
        return map.monsterSpawns.mapIndexedNotNull { idx, (monsterId, tx, ty) ->
            val spec = GameCatalog.monsterMap[monsterId] ?: return@mapIndexedNotNull null
            val wx = tx * 32f + 16f
            val wy = ty * 32f + 16f
            ActiveEnemy(
                uid = "${zoneId.id}_${monsterId}_$idx",
                spec = spec,
                x = wx,
                y = wy,
                spawnX = wx,
                spawnY = wy,
                hp = spec.maxHp,
                maxHp = spec.maxHp
            )
        }
    }

    private fun spawnEndlessDungeonEnemies(floor: Int): List<ActiveEnemy> {
        if (lanIsClient) return emptyList()
        val f = floor.coerceAtLeast(1)
        val ids = EndlessDungeonHelper.pickFloorMonsterIds(f)
        val coords = EndlessDungeonHelper.floorSpawnCoords
        return ids.mapIndexedNotNull { idx, monsterId ->
            val baseSpec = GameCatalog.monsterMap[monsterId] ?: return@mapIndexedNotNull null
            val scaled = EndlessDungeonHelper.scaleMonsterForFloor(baseSpec, f)
            val (tx, ty) = coords[idx % coords.size]
            val wx = tx * 32f + 16f
            val wy = ty * 32f + 16f
            ActiveEnemy(
                uid = "ed_f${f}_${monsterId}_$idx",
                spec = scaled,
                x = wx,
                y = wy,
                spawnX = wx,
                spawnY = wy,
                hp = scaled.maxHp,
                maxHp = scaled.maxHp
            )
        }
    }

    private fun clampCameraForDimensions(
        camX: Float,
        camY: Float,
        mapTilesW: Int,
        mapTilesH: Int,
        viewW: Float,
        viewH: Float
    ): Pair<Float, Float> {
        val mapW = mapTilesW * 32f
        val mapH = mapTilesH * 32f
        val cx = if (mapW <= viewW) (mapW - viewW) / 2f else camX.coerceIn(0f, mapW - viewW)
        val cy = if (mapH <= viewH) (mapH - viewH) / 2f else camY.coerceIn(0f, mapH - viewH)
        return cx to cy
    }

    private fun clampCamera(camX: Float, camY: Float, zoneId: ZoneId, viewW: Float, viewH: Float): Pair<Float, Float> {
        val zoneMap = GameCatalog.zones[zoneId] ?: return 0f to 0f
        return clampCameraForDimensions(camX, camY, zoneMap.width, zoneMap.height, viewW, viewH)
    }

    private fun collidesWithGrid(
        width: Int,
        height: Int,
        tiles: Array<Array<TileType>>,
        wx: Float,
        wy: Float
    ): Boolean {
        val radius = 10f
        val checks = listOf(
            wx - radius to wy - 4f,
            wx + radius to wy - 4f,
            wx - radius to wy + 10f,
            wx + radius to wy + 10f
        )
        for ((cx, cy) in checks) {
            val tx = (cx / 32f).toInt()
            val ty = (cy / 32f).toInt()
            if (tx !in 0 until width || ty !in 0 until height) return true
            if (GameCatalog.isSolidTile(tiles[ty][tx])) return true
        }
        return false
    }

    private fun findNearbyPrompt(
        s: GameUiState,
        px: Float,
        py: Float
    ): String? {
        val lang = s.settings.language
        val interior = s.activeInterior()
        val phase = s.currentTimePhase()
        val npc = GameCatalog.npcs.firstOrNull {
            val matchesContext = if (interior != null) {
                it.interiorId == interior.buildingId
            } else {
                it.zoneId == s.currentZone && it.interiorId == null
            }
            matchesContext && it.isAvailableAt(phase) &&
                hypot(it.tileX * 32f + 16f - px, it.tileY * 32f + 16f - py) <= 58f
        }
        if (npc != null) {
            return if (lang == AppLanguage.ID) "Bicara: ${npc.name(lang)}" else "Talk: ${npc.name(lang)}"
        }

        val map = GameCatalog.zones[s.currentZone] ?: return null
        val chests = interior?.chests ?: map.chests
        val chest = chests.firstOrNull {
            it.id !in s.openedChests && hypot(it.tileX * 32f + 16f - px, it.tileY * 32f + 16f - py) <= 52f
        }
        if (chest != null) {
            return if (lang == AppLanguage.ID) "Buka Peti" else "Open Chest"
        }

        if (interior != null) {
            if (hypot(interior.exitTileX * 32f + 16f - px, interior.exitTileY * 32f + 16f - py) <= 54f) {
                return if (lang == AppLanguage.ID) "Keluar: ${interior.name(lang)}" else "Exit: ${interior.name(lang)}"
            }
            return null
        }

        val door = map.doors.firstOrNull {
            hypot(it.tileX * 32f + 16f - px, it.tileY * 32f + 16f - py) <= 52f
        }
        if (door != null) {
            return if (lang == AppLanguage.ID) "Masuk: ${door.name(lang)}" else "Enter: ${door.name(lang)}"
        }

        if (s.currentZone == ZoneId.ENDLESS_DUNGEON &&
            hypot(31 * 32f + 16f - px, 11 * 32f + 16f - py) <= 52f
        ) {
            return if (s.dungeonFloorCleared || s.enemies.all { it.isDead }) {
                if (lang == AppLanguage.ID) "Naik ke Lantai ${s.currentDungeonFloor + 1}" else "Ascend to Floor ${s.currentDungeonFloor + 1}"
            } else {
                if (lang == AppLanguage.ID) "Tangga Terkunci (Kalahkan Monster)" else "Stairs Locked (Defeat Monsters)"
            }
        }

        val portal = map.portals.firstOrNull {
            hypot(it.tileX * 32f + 16f - px, it.tileY * 32f + 16f - py) <= 52f
        }
        if (portal != null) {
            return if (lang == AppLanguage.ID) portal.labelId else portal.labelEn
        }
        return null
    }

    private fun dirVector(dir: Direction): Pair<Float, Float> = when (dir) {
        Direction.DOWN -> 0f to 1f
        Direction.UP -> 0f to -1f
        Direction.LEFT -> -1f to 0f
        Direction.RIGHT -> 1f to 0f
    }

    private fun addItemToInventory(list: List<InventoryEntry>, itemId: String, count: Int): List<InventoryEntry> {
        val item = GameCatalog.getItem(itemId) ?: return list
        val copy = list.toMutableList()
        if (item.stackable) {
            val idx = copy.indexOfFirst { it.itemId == itemId }
            if (idx >= 0) {
                copy[idx] = copy[idx].copy(quantity = copy[idx].quantity + count)
                return copy
            }
        }
        if (copy.size < 40) {
            copy.add(InventoryEntry(itemId, count))
        }
        return copy
    }

    private fun removeItemFromInventory(list: List<InventoryEntry>, itemId: String, count: Int): List<InventoryEntry> {
        val copy = list.toMutableList()
        val idx = copy.indexOfFirst { it.itemId == itemId }
        if (idx >= 0) {
            val rem = copy[idx].quantity - count
            if (rem <= 0) copy.removeAt(idx) else copy[idx] = copy[idx].copy(quantity = rem)
        }
        return copy
    }

    fun saveProgress() {
        val s = _uiState.value
        if (s.screen != AppScreen.GAME) return
        val saveX = if (s.currentInteriorId != null) s.returnOutdoorX else s.playerX
        val saveY = if (s.currentInteriorId != null) s.returnOutdoorY else s.playerY
        viewModelScope.launch {
            repository.saveGameState(
                heroName = s.heroName,
                path = s.path,
                skin = s.skin,
                hair = s.hair,
                level = s.level,
                xp = s.xp,
                skillPoints = s.skillPoints,
                gold = s.gold,
                hp = s.hp,
                mp = s.mp,
                sta = s.sta,
                zoneId = s.currentZone,
                posX = saveX,
                posY = saveY,
                inventory = s.inventory,
                equipment = s.equipment,
                unlockedSkills = s.unlockedSkills,
                equippedSkills = s.equippedSkills,
                quests = s.quests,
                openedChests = s.openedChests,
                worldTimeSeconds = s.worldTimeSeconds,
                appearance = s.appearance,
                storyFlags = s.storyFlags,
                viewedChapters = s.viewedChapters,
                currentDungeonFloor = s.currentDungeonFloor,
                highestDungeonFloor = s.highestDungeonFloor,
                dungeonReturnZone = s.dungeonReturnZone,
                dungeonReturnX = s.dungeonReturnX,
                dungeonReturnY = s.dungeonReturnY
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.stopBgm()
        lan.disconnect()
    }
}
