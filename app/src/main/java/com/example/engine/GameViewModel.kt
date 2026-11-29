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
    val tickCounter: Long = 0L
) {
    fun computeStats(): HeroStats {
        var hpB = 80 + (level - 1) * 18 + path.bonusHp
        var mpB = 30 + (level - 1) * 8 + path.bonusMp
        val staB = 100 + (level - 1) * 4
        var atkB = 12 + (level - 1) * 4 + path.bonusAtk
        var magB = 10 + (level - 1) * 4 + path.bonusMag
        var defB = 6 + (level - 1) * 2 + path.bonusDef
        var spdB = 115 + (level - 1) * 2
        var crit = 0.08f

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

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    @Volatile private var joyX = 0f
    @Volatile private var joyY = 0f
    @Volatile private var tapTargetX: Float? = null
    @Volatile private var tapTargetY: Float? = null
    @Volatile private var attackCooldown = 0f
    @Volatile private var autoAttackCooldown = 0f
    @Volatile private var staRegenAccum = 0f
    @Volatile private var mpRegenAccum = 0f
    @Volatile private var lanSyncAccum = 0f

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
    }

    fun setJoystickVector(dx: Float, dy: Float) {
        joyX = dx.coerceIn(-1f, 1f)
        joyY = dy.coerceIn(-1f, 1f)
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

    fun startNewGame(name: String, path: HeroPath, skin: SkinTone, hair: HairColor) {
        audio.playSfx(SfxType.LEVEL_UP)
        val starterWeapon = when (path) {
            HeroPath.SWORD -> "wooden_sword"
            HeroPath.MAGIC -> "wooden_staff"
            HeroPath.SUPPORT -> "dagger"
        }
        val starterSkill = when (path) {
            HeroPath.SWORD -> "sw_slash"
            HeroPath.MAGIC -> "mg_fireball"
            HeroPath.SUPPORT -> "sp_heal"
        }
        val starterEq = EquipmentLoadout(
            weaponId = starterWeapon,
            armorId = if (path == HeroPath.MAGIC) "mage_robe" else "leather_vest",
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
            settings = _uiState.value.settings
        )
        val stats = baseState.computeStats()
        val ready = baseState.copy(
            hp = stats.maxHp,
            mp = stats.maxMp,
            sta = stats.maxSta,
            enemies = spawnZoneEnemies(ZoneId.ARS),
            zoneBannerText = ZoneId.ARS.title(baseState.settings.language),
            zoneBannerTimer = 2.0f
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
            val zone = ZoneId.entries.firstOrNull { it.id == save.zoneId } ?: ZoneId.ARS
            val loaded = GameUiState(
                screen = AppScreen.GAME,
                hasSaveData = true,
                heroName = save.heroName,
                path = path,
                skin = skin,
                hair = hair,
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
                enemies = spawnZoneEnemies(zone),
                settings = _uiState.value.settings,
                zoneBannerText = zone.title(_uiState.value.settings.language),
                zoneBannerTimer = 2.0f
            )
            _uiState.value = loaded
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
        _uiState.update { it.copy(activeModal = ActiveModal.NONE, activeNpc = null, dialoguePage = 0) }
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
        var s = _uiState.value
        val stats = s.computeStats()
        val zoneMap = GameCatalog.zones[s.currentZone] ?: return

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
        staRegenAccum += dt * (if (s.currentZone.isSafeHub) 22f else 14f)
        if (staRegenAccum >= 1f) {
            val add = staRegenAccum.toInt()
            staRegenAccum -= add
            nextSta = (nextSta + add).coerceAtMost(stats.maxSta)
        }
        mpRegenAccum += dt * (if (s.currentZone.isSafeHub) 8f else 3f)
        if (mpRegenAccum >= 1f) {
            val add = mpRegenAccum.toInt()
            mpRegenAccum -= add
            nextMp = (nextMp + add).coerceAtMost(stats.maxMp)
        }

        // Player Movement
        var mvX = joyX
        var mvY = joyY
        if (mvX == 0f && mvY == 0f && tapTargetX != null && tapTargetY != null) {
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
            if (!collidesWithMap(zoneMap, px + vx, py)) px += vx
            if (!collidesWithMap(zoneMap, px, py + vy)) py += vy
            facing = if (abs(mvX) > abs(mvY)) {
                if (mvX > 0) Direction.RIGHT else Direction.LEFT
            } else {
                if (mvY > 0) Direction.DOWN else Direction.UP
            }
            if (anim == PlayerAnimState.IDLE) anim = PlayerAnimState.WALK
        } else if (anim == PlayerAnimState.WALK) {
            anim = PlayerAnimState.IDLE
        }

        var animTimer = s.animTimer + dt
        if (!anim.loop && animTimer >= anim.frameCount.toFloat() / anim.fps) {
            anim = if (moving) PlayerAnimState.WALK else PlayerAnimState.IDLE
            animTimer = 0f
        }

        // Nearby interaction prompt (NPC, Portal, Chest)
        val interactPrompt = findNearbyPrompt(s.currentZone, px, py, s.openedChests, s.settings.language)

        // Update VFX & Floating text
        val nextVfx = s.vfxList.mapNotNull { v ->
            val t = v.timer + dt
            if (t >= v.duration) null else v.copy(timer = t)
        }.toMutableList()

        val nextFloats = s.floatingTexts.mapNotNull { ft ->
            val t = ft.timer - dt
            if (t <= 0f) null else ft.copy(y = ft.y - 24f * dt, timer = t)
        }.toMutableList()

        // Update Enemies & Combat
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

        // Step Projectiles
        for (proj in s.projectiles) {
            val nx = proj.x + proj.vx * dt
            val ny = proj.y + proj.vy * dt
            val nLife = proj.life - dt
            if (nLife <= 0f || collidesWithMap(zoneMap, nx, ny)) continue

            var hit = false
            if (proj.fromPlayer) {
                for (i in nextEnemies.indices) {
                    val en = nextEnemies[i]
                    if (en.isDead) continue
                    val hitR = (en.spec.widthPx * 0.45f).coerceAtLeast(18f)
                    if (hypot(nx - en.x, ny - en.y) <= hitR) {
                        val crit = Random.nextFloat() < stats.critChance
                        val dmg = if (crit) (proj.damage * 1.6f).toInt() else proj.damage
                        val rem = (en.hp - dmg).coerceAtLeast(0)
                        nextVfx.add(ActiveVfx(UUID.randomUUID().toString(), "impact", en.x, en.y, duration = 0.4f))
                        nextFloats.add(FloatingText(UUID.randomUUID().toString(), if (crit) "$dmg!" else "$dmg", en.x, en.y - 24f, if (crit) FireLight else UiWhite))
                        audio.playSfx(SfxType.HIT)
                        if (rem == 0) {
                            nextEnemies[i] = en.copy(hp = 0, isDead = true, respawnTimer = if (en.spec.isBoss) 35f else 12f)
                            val reward = handleEnemyDefeated(en.spec, nextInv, nextQuests, nextFloats, en.x, en.y, s.settings.language)
                            nextXp += reward.first
                            nextGold += reward.second
                        } else {
                            val newPhase = computeBossPhase(en.spec, rem, en.maxHp, en.bossPhase)
                            if (newPhase > en.bossPhase) {
                                audio.playSfx(SfxType.BOSS_PHASE)
                                nextFloats.add(FloatingText(UUID.randomUUID().toString(), "PHASE $newPhase!", en.x, en.y - 48f, FireMid))
                            }
                            nextEnemies[i] = en.copy(hp = rem, hurtFlash = 0.16f, bossPhase = newPhase)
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
                    nextFloats.add(FloatingText(UUID.randomUUID().toString(), "-$taken", px, py - 24f, UiBloodRed))
                    hit = true
                }
            }
            if (!hit) {
                nextProjectiles.add(proj.copy(x = nx, y = ny, life = nLife))
            }
        }

        // Step Enemies AI
        for (i in nextEnemies.indices) {
            var en = nextEnemies[i]
            if (en.isDead) {
                val rt = en.respawnTimer - dt
                if (rt <= 0f) {
                    en = en.copy(
                        x = en.spawnX, y = en.spawnY,
                        hp = en.maxHp, bossPhase = 1, isDead = false, respawnTimer = 0f, telegraphTimer = 0f
                    )
                } else {
                    en = en.copy(respawnTimer = rt)
                }
                nextEnemies[i] = en
                continue
            }

            val hf = (en.hurtFlash - dt).coerceAtLeast(0f)
            val cd = (en.attackCooldown - dt).coerceAtLeast(0f)
            val distToPlayer = hypot(px - en.x, py - en.y)

            // Boss / monster attack telegraph countdown
            if (en.telegraphTimer > 0f) {
                val tt = en.telegraphTimer - dt
                if (tt <= 0f) {
                    // Execute telegraphed strike
                    val strikeRadius = if (en.spec.isBoss) 68f else 44f
                    nextVfx.add(ActiveVfx(UUID.randomUUID().toString(), if (en.spec.element == ElementType.DARK) "lightning" else "impact", en.telegraphX, en.telegraphY, duration = 0.45f))
                    if (nextHurtTimer <= 0f && nextDodge <= 0f && hypot(px - en.telegraphX, py - en.telegraphY) <= strikeRadius) {
                        val mult = if (en.bossPhase >= 3) 1.35f else if (en.bossPhase == 2) 1.15f else 1f
                        val taken = ((en.spec.atk * mult).toInt() - stats.def / 2).coerceAtLeast(4)
                        nextHp = (nextHp - taken).coerceAtLeast(0)
                        nextHurtTimer = 0.6f
                        audio.playSfx(SfxType.HIT)
                        audio.vibrate(55L)
                        nextFloats.add(FloatingText(UUID.randomUUID().toString(), "-$taken", px, py - 24f, UiBloodRed))
                    }
                    en = en.copy(telegraphTimer = 0f, attackCooldown = if (en.bossPhase >= 2) 1.4f else 2.0f, hurtFlash = hf)
                } else {
                    en = en.copy(telegraphTimer = tt, attackCooldown = cd, hurtFlash = hf)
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
                        if (en.spec.attackRange > 100f) {
                            // Ranged magic / fire breath projectile
                            val dx = (px - en.x) / distToPlayer.coerceAtLeast(1f)
                            val dy = (py - en.y) / distToPlayer.coerceAtLeast(1f)
                            nextProjectiles.add(
                                Projectile(UUID.randomUUID().toString(), false, en.spec.element, en.x, en.y, dx * 210f, dy * 210f, en.spec.atk)
                            )
                            en = en.copy(facing = dir, attackCooldown = 2.1f, hurtFlash = hf, stateTimer = en.stateTimer + dt)
                        } else {
                            // Start ground telegraph before melee/AOE hit!
                            en = en.copy(facing = dir, telegraphTimer = if (en.spec.isBoss) 0.7f else 0.45f, telegraphX = px, telegraphY = py, hurtFlash = hf)
                        }
                    } else {
                        en = en.copy(facing = dir, attackCooldown = cd, hurtFlash = hf, stateTimer = en.stateTimer + dt)
                    }
                } else {
                    val stepX = ((px - en.x) / distToPlayer) * en.spec.speed * dt
                    val stepY = ((py - en.y) / distToPlayer) * en.spec.speed * dt
                    var nx = en.x; var ny = en.y
                    if (!collidesWithMap(zoneMap, nx + stepX, ny)) nx += stepX
                    if (!collidesWithMap(zoneMap, nx, ny + stepY)) ny += stepY
                    en = en.copy(x = nx, y = ny, facing = dir, attackCooldown = cd, hurtFlash = hf, stateTimer = en.stateTimer + dt)
                }
            } else {
                en = en.copy(attackCooldown = cd, hurtFlash = hf, stateTimer = en.stateTimer + dt * 0.6f)
            }
            nextEnemies[i] = en
        }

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

        // Auto-Attack if enabled in Settings
        if (s.settings.autoAttack && autoAttackCooldown <= 0f) {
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
            lan.sendPlayerState(s.heroName, s.path, s.skin, s.hair, s.currentZone, px, py, facing, anim)
        }

        // Game Over check
        val nextModal = if (nextHp <= 0) ActiveModal.GAME_OVER else s.activeModal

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
            projectiles = nextProjectiles,
            floatingTexts = nextFloats,
            inventory = nextInv,
            quests = nextQuests,
            skillCooldowns = nextCooldowns,
            nearbyInteractPrompt = interactPrompt,
            fps = currentFps,
            activeModal = nextModal,
            tickCounter = s.tickCounter + 1
        )
    }

    fun triggerBasicAttack() {
        val s = _uiState.value
        if (s.activeModal != ActiveModal.NONE || attackCooldown > 0f) return
        attackCooldown = 0.36f
        val stats = s.computeStats()
        val vfxList = s.vfxList.toMutableList()
        val floats = s.floatingTexts.toMutableList()
        val inv = s.inventory.toMutableList()
        val quests = s.quests.toMutableMap()
        val enemies = s.enemies.toMutableList()
        val projs = s.projectiles.toMutableList()

        val (dx, dy) = dirVector(s.facing)
        var xpGain = 0; var goldGain = 0

        if (s.path == HeroPath.MAGIC || GameCatalog.getItem(s.equipment.weaponId ?: "")?.id?.contains("bow") == true) {
            audio.playSfx(SfxType.FIREBALL)
            val weaponEl = GameCatalog.getItem(s.equipment.weaponId ?: "")?.element ?: ElementType.FIRE
            projs.add(
                Projectile(
                    UUID.randomUUID().toString(), true,
                    if (s.path == HeroPath.MAGIC) weaponEl else ElementType.WIND,
                    s.playerX + dx * 16f, s.playerY + dy * 16f,
                    dx * 320f, dy * 320f,
                    damage = (stats.mag * 1.15f + stats.atk * 0.4f).toInt()
                )
            )
            _uiState.update {
                it.copy(
                    animState = PlayerAnimState.CAST,
                    animTimer = 0f,
                    projectiles = projs
                )
            }
        } else {
            audio.playSfx(SfxType.SLASH)
            val hitX = s.playerX + dx * 28f
            val hitY = s.playerY + dy * 28f
            vfxList.add(ActiveVfx(UUID.randomUUID().toString(), "slash", hitX, hitY, s.facing, duration = 0.35f))

            for (i in enemies.indices) {
                val en = enemies[i]
                if (en.isDead) continue
                val range = 44f + (en.spec.widthPx * 0.35f)
                if (hypot(en.x - hitX, en.y - hitY) <= range) {
                    val crit = Random.nextFloat() < stats.critChance
                    val dmg = ((stats.atk * 1.15f) * (if (crit) 1.6f else 1f)).toInt()
                    val rem = (en.hp - dmg).coerceAtLeast(0)
                    audio.playSfx(SfxType.HIT)
                    audio.vibrate(25L)
                    floats.add(FloatingText(UUID.randomUUID().toString(), if (crit) "$dmg!" else "$dmg", en.x, en.y - 24f, if (crit) FireLight else UiWhite))
                    if (rem == 0) {
                        enemies[i] = en.copy(hp = 0, isDead = true, respawnTimer = if (en.spec.isBoss) 35f else 12f)
                        val rw = handleEnemyDefeated(en.spec, inv, quests, floats, en.x, en.y, s.settings.language)
                        xpGain += rw.first; goldGain += rw.second
                    } else {
                        val phase = computeBossPhase(en.spec, rem, en.maxHp, en.bossPhase)
                        enemies[i] = en.copy(hp = rem, hurtFlash = 0.16f, bossPhase = phase)
                    }
                }
            }

            _uiState.update {
                it.copy(
                    animState = PlayerAnimState.ATTACK,
                    animTimer = 0f,
                    enemies = enemies,
                    vfxList = vfxList,
                    floatingTexts = floats,
                    inventory = inv,
                    quests = quests,
                    xp = it.xp + xpGain,
                    gold = it.gold + goldGain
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
        _uiState.update {
            it.copy(sta = it.sta - 20, dodgeTimer = 0.28f, vfxList = vfx)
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
            floats.add(FloatingText(UUID.randomUUID().toString(), "+$heal HP", s.playerX, s.playerY - 26f, WindLight))
        }
        if (skill.buffDurationSec > 0f) {
            nextBuff = skill.buffDurationSec
            audio.playSfx(SfxType.LEVEL_UP)
            vfxList.add(ActiveVfx(UUID.randomUUID().toString(), "buff", s.playerX, s.playerY, duration = 0.65f))
        }

        if (skill.powerMultiplier > 0f) {
            val basePower = if (skill.id.startsWith("mg_")) stats.mag else (stats.atk + stats.mag * 0.4f).toInt()
            val dmg = (basePower * skill.powerMultiplier).toInt()
            if (skill.id == "mg_fireball" || skill.id == "mg_gale_blade") {
                audio.playSfx(SfxType.FIREBALL)
                val (dx, dy) = dirVector(s.facing)
                projs.add(Projectile(UUID.randomUUID().toString(), true, skill.element, s.playerX, s.playerY, dx * 340f, dy * 340f, dmg))
            } else {
                audio.playSfx(SfxType.SLASH)
                val vfxType = when (skill.element) {
                    ElementType.LIGHTNING -> "lightning"
                    ElementType.FIRE -> "impact"
                    else -> "slash"
                }
                vfxList.add(ActiveVfx(UUID.randomUUID().toString(), vfxType, s.playerX, s.playerY, s.facing, duration = 0.55f))
                for (i in enemies.indices) {
                    val en = enemies[i]
                    if (en.isDead) continue
                    if (hypot(en.x - s.playerX, en.y - s.playerY) <= 135f) {
                        val rem = (en.hp - dmg).coerceAtLeast(0)
                        floats.add(FloatingText(UUID.randomUUID().toString(), "$dmg!", en.x, en.y - 26f, skill.element.light))
                        if (rem == 0) {
                            enemies[i] = en.copy(hp = 0, isDead = true, respawnTimer = if (en.spec.isBoss) 35f else 12f)
                            val rw = handleEnemyDefeated(en.spec, inv, quests, floats, en.x, en.y, s.settings.language)
                            xpGain += rw.first; goldGain += rw.second
                        } else {
                            enemies[i] = en.copy(hp = rem, hurtFlash = 0.2f, bossPhase = computeBossPhase(en.spec, rem, en.maxHp, en.bossPhase))
                        }
                    }
                }
            }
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
                floatingTexts = floats,
                projectiles = projs,
                enemies = enemies,
                inventory = inv,
                quests = quests,
                xp = it.xp + xpGain,
                gold = it.gold + goldGain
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
        val s = _uiState.value
        val zoneMap = GameCatalog.zones[s.currentZone] ?: return

        // 1. Check NPCs
        val npc = GameCatalog.npcs.firstOrNull {
            it.zoneId == s.currentZone && hypot(it.tileX * 32f + 16f - s.playerX, it.tileY * 32f + 16f - s.playerY) <= 58f
        }
        if (npc != null) {
            audio.playSfx(SfxType.CLICK)
            // If player has completed this NPC's quest, grant reward!
            val qId = npc.questId
            val qp = if (qId != null) s.quests[qId] else null
            val qData = if (qId != null) GameCatalog.questMap[qId] else null
            if (qp != null && qData != null && qp.accepted && !qp.completed && qp.kills >= qData.targetCount) {
                completeQuest(qData)
            }
            _uiState.update { it.copy(activeModal = ActiveModal.DIALOGUE, activeNpc = npc, dialoguePage = 0) }
            return
        }

        // 2. Check Chests
        val chest = zoneMap.chests.firstOrNull {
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

        // 3. Check Portals
        val portal = zoneMap.portals.firstOrNull {
            hypot(it.tileX * 32f + 16f - s.playerX, it.tileY * 32f + 16f - s.playerY) <= 52f
        }
        if (portal != null) {
            travelToZone(portal.targetZone, portal.targetTileX * 32f + 16f, portal.targetTileY * 32f + 16f)
        }
    }

    fun travelToZone(targetZone: ZoneId, spawnX: Float? = null, spawnY: Float? = null) {
        audio.playSfx(SfxType.DODGE)
        val x = spawnX ?: (11 * 32f + 16f)
        val y = spawnY ?: (10 * 32f + 16f)
        val lang = _uiState.value.settings.language
        _uiState.update {
            it.copy(
                currentZone = targetZone,
                playerX = x,
                playerY = y,
                enemies = spawnZoneEnemies(targetZone),
                projectiles = emptyList(),
                vfxList = listOf(ActiveVfx(UUID.randomUUID().toString(), "buff", x, y, duration = 0.5f)),
                zoneBannerText = targetZone.title(lang),
                zoneBannerTimer = 2.0f,
                activeModal = ActiveModal.NONE
            )
        }
        saveProgress()
    }

    fun advanceDialogue() {
        val s = _uiState.value
        val npc = s.activeNpc ?: return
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

    fun respawnAtArs() {
        val stats = _uiState.value.computeStats()
        audio.playSfx(SfxType.HEAL)
        _uiState.update {
            it.copy(
                currentZone = ZoneId.ARS,
                playerX = 11 * 32f + 16f,
                playerY = 10 * 32f + 16f,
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
                if (item.id == "teleport_scroll") {
                    val inv = removeItemFromInventory(s.inventory, itemId, 1)
                    _uiState.update { it.copy(inventory = inv) }
                    travelToZone(ZoneId.ARS)
                    return
                }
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

    fun sellInventoryItem(itemId: String) {
        val item = GameCatalog.getItem(itemId) ?: return
        if (item.category == ItemCategory.QUEST || item.price <= 0) return
        val s = _uiState.value
        val inv = removeItemFromInventory(s.inventory, itemId, 1)
        val sellGold = (item.price * 0.6f).toInt().coerceAtLeast(4)
        audio.playSfx(SfxType.CHEST)
        _uiState.update { it.copy(inventory = inv, gold = it.gold + sellGold) }
        saveProgress()
    }

    fun buyShopItem(itemId: String) {
        val item = GameCatalog.getItem(itemId) ?: return
        val s = _uiState.value
        if (s.gold < item.price || s.inventory.size >= 40) return
        audio.playSfx(SfxType.CHEST)
        _uiState.update {
            it.copy(
                gold = it.gold - item.price,
                inventory = addItemToInventory(it.inventory, itemId, 1)
            )
        }
        saveProgress()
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
            val nextQ = s.quests.toMutableMap().apply {
                put(q.id, QuestProgress(q.id, accepted = true, kills = q.targetCount, completed = true))
            }
            val nextInv = if (q.rewardItemId != null) addItemToInventory(s.inventory, q.rewardItemId, 1) else s.inventory
            val floats = s.floatingTexts + FloatingText(UUID.randomUUID().toString(), "QUEST CLEAR! +${q.rewardGold}G", s.playerX, s.playerY - 36f, UiGold)
            s.copy(
                quests = nextQ,
                inventory = nextInv,
                gold = s.gold + q.rewardGold,
                xp = s.xp + q.rewardXp,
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
        lang: AppLanguage
    ): Pair<Int, Int> {
        // Drop item
        if (spec.dropItemIds.isNotEmpty() && Random.nextFloat() < (if (spec.isBoss) 1.0f else 0.72f)) {
            val dropId = spec.dropItemIds[Random.nextInt(spec.dropItemIds.size)]
            val updated = addItemToInventory(inv, dropId, 1)
            inv.clear()
            inv.addAll(updated)
            val itemName = GameCatalog.getItem(dropId)?.name(lang) ?: dropId
            floats.add(FloatingText(UUID.randomUUID().toString(), "+$itemName", x, y - 38f, RarityRare))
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

    private fun collidesWithMap(map: ZoneMap, wx: Float, wy: Float): Boolean {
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
            if (tx !in 0 until map.width || ty !in 0 until map.height) return true
            if (GameCatalog.isSolidTile(map.tiles[ty][tx])) return true
        }
        return false
    }

    private fun findNearbyPrompt(
        zone: ZoneId,
        px: Float,
        py: Float,
        openedChests: Set<String>,
        lang: AppLanguage
    ): String? {
        val npc = GameCatalog.npcs.firstOrNull {
            it.zoneId == zone && hypot(it.tileX * 32f + 16f - px, it.tileY * 32f + 16f - py) <= 58f
        }
        if (npc != null) {
            return if (lang == AppLanguage.ID) "Bicara: ${npc.name(lang)}" else "Talk: ${npc.name(lang)}"
        }
        val map = GameCatalog.zones[zone] ?: return null
        val chest = map.chests.firstOrNull {
            it.id !in openedChests && hypot(it.tileX * 32f + 16f - px, it.tileY * 32f + 16f - py) <= 52f
        }
        if (chest != null) {
            return if (lang == AppLanguage.ID) "Buka Peti" else "Open Chest"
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
                posX = s.playerX,
                posY = s.playerY,
                inventory = s.inventory,
                equipment = s.equipment,
                unlockedSkills = s.unlockedSkills,
                equippedSkills = s.equippedSkills,
                quests = s.quests,
                openedChests = s.openedChests
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        audio.stopBgm()
        lan.disconnect()
    }
}
