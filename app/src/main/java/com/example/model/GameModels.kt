package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class HeroPath(
    val id: String,
    val labelEn: String,
    val labelId: String,
    val bonusAtk: Int,
    val bonusMag: Int,
    val bonusDef: Int,
    val bonusHp: Int,
    val bonusMp: Int
) {
    SWORD("sword", "Sword Path", "Jalur Pedang", 8, 2, 5, 40, 10),
    MAGIC("magic", "Magic Path", "Jalur Sihir", 2, 10, 2, 15, 50),
    SUPPORT("support", "Support Path", "Jalur Pendukung", 4, 6, 4, 30, 35)
}

enum class SkinTone(val id: Int, val light: Int, val mid: Int, val shadow: Int) {
    SKIN_1(1, 0xFFF5D5B0.toInt(), 0xFFD4A574.toInt(), 0xFFA67C52.toInt()),
    SKIN_2(2, 0xFFE8C9A0.toInt(), 0xFFB8935E.toInt(), 0xFF8B6A3E.toInt()),
    SKIN_3(3, 0xFF8B6B4A.toInt(), 0xFF5C4030.toInt(), 0xFF3A2A1A.toInt())
}

enum class HairColor(val id: String, val light: Int, val shadow: Int) {
    BROWN("brown", 0xFF6B4A2E.toInt(), 0xFF4A2F1A.toInt()),
    BLACK("black", 0xFF2A2018.toInt(), 0xFF1A0F05.toInt()),
    BLONDE("blonde", 0xFFE8D4A2.toInt(), 0xFFB8951A.toInt()),
    RED("red", 0xFFC43A1A.toInt(), 0xFF8B2E2E.toInt()),
    WHITE("white", 0xFFF5F0E5.toInt(), 0xFFB0B0B0.toInt())
}

enum class Direction(val id: String) {
    DOWN("down"),
    UP("up"),
    LEFT("left"),
    RIGHT("right")
}

enum class PlayerAnimState(val frameCount: Int, val fps: Int, val loop: Boolean) {
    IDLE(4, 6, true),
    WALK(8, 10, true),
    ATTACK(6, 12, false),
    CAST(5, 10, false),
    HURT(2, 15, false),
    DEATH(6, 8, false)
}

enum class ElementType(val light: Color, val mid: Color, val shadow: Color) {
    PHYSICAL(UiWhite, RarityCommon, UiMediumBrown),
    FIRE(FireLight, FireMid, FireShadow),
    WATER(WaterLight, WaterMid, WaterShadow),
    WIND(WindLight, WindMid, WindShadow),
    EARTH(EarthLight, EarthMid, EarthShadow),
    LIGHTNING(LightningLight, LightningMid, LightningShadow),
    DARK(DarkLight, DarkMid, DarkShadow),
    HOLY(HolyLight, HolyMid, HolyShadow)
}

enum class Rarity(val color: Color, val labelEn: String, val labelId: String) {
    COMMON(RarityCommon, "Common", "Biasa"),
    UNCOMMON(RarityUncommon, "Uncommon", "Tak Umum"),
    RARE(RarityRare, "Rare", "Langka"),
    EPIC(RarityEpic, "Epic", "Epik"),
    LEGENDARY(RarityLegendary, "Legendary", "Legendaris")
}

enum class ItemCategory(val labelEn: String, val labelId: String) {
    WEAPON("Weapon", "Senjata"),
    ARMOR("Armor", "Zirah"),
    HELM("Helm", "Helm"),
    BOOTS("Boots", "Sepatu"),
    ACCESSORY("Accessory", "Aksesori"),
    CONSUMABLE("Consumable", "Konsumsi"),
    MATERIAL("Material", "Bahan"),
    QUEST("Quest", "Misi")
}

enum class EquipSlot {
    WEAPON, ARMOR, HELM, BOOTS, RING_1, RING_2, AMULET
}

data class GameItem(
    val id: String,
    val nameEn: String,
    val nameId: String,
    val category: ItemCategory,
    val rarity: Rarity,
    val descriptionEn: String,
    val descriptionId: String,
    val price: Int,
    val atkBonus: Int = 0,
    val magBonus: Int = 0,
    val defBonus: Int = 0,
    val spdBonus: Int = 0,
    val hpBonus: Int = 0,
    val mpBonus: Int = 0,
    val healHp: Int = 0,
    val restoreMp: Int = 0,
    val restoreSta: Int = 0,
    val element: ElementType = ElementType.PHYSICAL,
    val stackable: Boolean = true
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.ID) descriptionId else descriptionEn
}

data class InventoryEntry(
    val itemId: String,
    val quantity: Int = 1
)

data class EquipmentLoadout(
    val weaponId: String? = "wooden_sword",
    val armorId: String? = "leather_vest",
    val helmId: String? = "leather_cap",
    val bootsId: String? = "leather_boots",
    val ring1Id: String? = null,
    val ring2Id: String? = null,
    val amuletId: String? = null
) {
    fun getSlot(slot: EquipSlot): String? = when (slot) {
        EquipSlot.WEAPON -> weaponId
        EquipSlot.ARMOR -> armorId
        EquipSlot.HELM -> helmId
        EquipSlot.BOOTS -> bootsId
        EquipSlot.RING_1 -> ring1Id
        EquipSlot.RING_2 -> ring2Id
        EquipSlot.AMULET -> amuletId
    }

    fun withSlot(slot: EquipSlot, itemId: String?): EquipmentLoadout = when (slot) {
        EquipSlot.WEAPON -> copy(weaponId = itemId)
        EquipSlot.ARMOR -> copy(armorId = itemId)
        EquipSlot.HELM -> copy(helmId = itemId)
        EquipSlot.BOOTS -> copy(bootsId = itemId)
        EquipSlot.RING_1 -> copy(ring1Id = itemId)
        EquipSlot.RING_2 -> copy(ring2Id = itemId)
        EquipSlot.AMULET -> copy(amuletId = itemId)
    }

    fun allEquippedIds(): List<String> = listOfNotNull(
        weaponId, armorId, helmId, bootsId, ring1Id, ring2Id, amuletId
    )
}

enum class SkillTier(val color: Color, val labelEn: String, val labelId: String) {
    BEGINNER(TierBeginnerBronze, "Beginner", "Pemula"),
    INTERMEDIATE(TierIntermediateSilver, "Intermediate", "Menengah"),
    ADVANCED(TierAdvancedGold, "Advanced", "Lanjutan"),
    MASTER(TierMasterBlue, "Master", "Master"),
    SAINT(TierSaintPurple, "Saint", "Suci"),
    GOD(TierGodRainbow, "God", "Dewa")
}

data class SkillNode(
    val id: String,
    val col: Int, // 0..5
    val row: Int, // 0..3
    val nameEn: String,
    val nameId: String,
    val descEn: String,
    val descId: String,
    val tier: SkillTier,
    val element: ElementType,
    val mpCost: Int,
    val cooldownSec: Float,
    val powerMultiplier: Float,
    val healAmount: Int = 0,
    val buffDurationSec: Float = 0f,
    val prereqIds: List<String> = emptyList(),
    val isPassive: Boolean = false
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.ID) descId else descEn
}

enum class CraftingStation(val labelEn: String, val labelId: String) {
    BLACKSMITH("Blacksmith Forge", "Tempa Pandai Besi"),
    ALCHEMIST("Alchemy Lab", "Lab Alkimia"),
    COOK("Campfire Kitchen", "Dapur Petualang")
}

data class RecipeIngredient(
    val itemId: String,
    val count: Int
)

data class CraftingRecipe(
    val id: String,
    val station: CraftingStation,
    val outputItemId: String,
    val outputCount: Int = 1,
    val goldCost: Int = 0,
    val ingredients: List<RecipeIngredient>
)

enum class ZoneId(
    val id: String,
    val nameEn: String,
    val nameId: String,
    val subtitleEn: String,
    val subtitleId: String,
    val isSafeHub: Boolean = false
) {
    ARS("grassland_ars", "Ars Village", "Desa Ars", "Peaceful Grassland Hub", "Padang Rumput Damai", true),
    SHARIA("city_sharia", "Sharia City", "Kota Sharia", "City of Magic & Trade", "Kota Sihir & Dagang", true),
    RATAKIA("dungeon_ratakia", "Ratakia Dungeon", "Penjara Bawah Tanah Ratakia", "Ancient Stone Ruins", "Reruntuhan Batu Kuno", false),
    RAPAN("desert_rapan", "Rapan Desert", "Gurun Rapan", "Sun-Scorched Dunes", "Bukit Pasir Membara", false),
    RIKARISU("demon_rikarisu", "Rikarisu Realm", "Wilayah Iblis Rikarisu", "Obsidian Demon Lands", "Tanah Iblis Obsidian", false),
    ROA("fortress_roa", "Roa Fortress", "Benteng Roa", "Citadel of the Final Clash", "Benteng Pertempuran Akhir", false);

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.ID) subtitleId else subtitleEn
}

enum class TileType {
    GRASS, GRASS_FLOWER, DIRT_PATH, STONE_PATH, TREE, ROCK, WATER, BRIDGE, HOUSE_WALL, HOUSE_ROOF, HOUSE_DOOR, FENCE, SIGNPOST,
    CITY_PLAZA, CITY_BRICK, MAGIC_PILLAR, BOOKSHELF, SHOP_COUNTER, GUILD_EMBLEM,
    DUNGEON_FLOOR, DUNGEON_WALL, TORCH, STAIRS, CHEST_CLOSED, CHEST_OPEN, SPIKE_TRAP, PORTAL,
    SAND, DUNE, CACTUS, OASIS, DESERT_TENT, BONES,
    DEMON_GROUND, OBSIDIAN_WALL, FIRE_CRACK, DEMON_ALTAR,
    FORTRESS_FLOOR, FORTRESS_WALL, IRON_GATE, BANNER, CANNON
}

data class NpcSpec(
    val id: String,
    val nameEn: String,
    val nameId: String,
    val roleEn: String,
    val roleId: String,
    val zoneId: ZoneId,
    val tileX: Int,
    val tileY: Int,
    val dialogueEn: List<String>,
    val dialogueId: List<String>,
    val shopItemIds: List<String> = emptyList(),
    val station: CraftingStation? = null,
    val questId: String? = null,
    val isCitizen: Boolean = false
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
    fun role(lang: AppLanguage): String = if (lang == AppLanguage.ID) roleId else roleEn
    fun dialogue(lang: AppLanguage): List<String> = if (lang == AppLanguage.ID) dialogueId else dialogueEn
}

enum class MonsterRank(val label: String, val color: Color) {
    F("F", RarityCommon),
    E("E", RarityUncommon),
    D("D", RarityRare),
    C("C", WindMid),
    B("B", RarityEpic),
    A("A", FireMid),
    S("S", RarityLegendary),
    BOSS("BOSS", UiBloodRed)
}

data class MonsterSpec(
    val id: String,
    val nameEn: String,
    val nameId: String,
    val rank: MonsterRank,
    val widthPx: Int,
    val heightPx: Int,
    val maxHp: Int,
    val atk: Int,
    val speed: Float,
    val aggroRange: Float,
    val attackRange: Float,
    val xpReward: Int,
    val goldReward: Int,
    val dropItemIds: List<String>,
    val element: ElementType,
    val isBoss: Boolean = false,
    val loreEn: String = "",
    val loreId: String = ""
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
}

data class ActiveEnemy(
    val uid: String,
    val spec: MonsterSpec,
    val x: Float,
    val y: Float,
    val spawnX: Float,
    val spawnY: Float,
    val hp: Int,
    val maxHp: Int,
    val facing: Direction = Direction.DOWN,
    val stateTimer: Float = 0f,
    val attackCooldown: Float = 0f,
    val telegraphTimer: Float = 0f,
    val telegraphX: Float = 0f,
    val telegraphY: Float = 0f,
    val hurtFlash: Float = 0f,
    val bossPhase: Int = 1,
    val isDead: Boolean = false,
    val respawnTimer: Float = 0f
)

data class ActiveVfx(
    val id: String,
    val type: String, // slash, fireball, impact, heal, buff, level_up, dodge_dust, portal, earth_spike, lightning, water_splash, wind_slash
    val x: Float,
    val y: Float,
    val dir: Direction = Direction.DOWN,
    val timer: Float = 0f,
    val duration: Float = 0.45f
)

data class Projectile(
    val id: String,
    val fromPlayer: Boolean,
    val element: ElementType,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val damage: Int,
    val life: Float = 1.6f
)

data class FloatingText(
    val id: String,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color,
    val timer: Float = 0.8f
)

data class ZonePortal(
    val tileX: Int,
    val tileY: Int,
    val targetZone: ZoneId,
    val targetTileX: Int,
    val targetTileY: Int,
    val labelEn: String,
    val labelId: String
)

data class ZoneChest(
    val id: String,
    val tileX: Int,
    val tileY: Int,
    val rewardItemId: String,
    val rewardGold: Int
)

data class ZoneMap(
    val zoneId: ZoneId,
    val width: Int,
    val height: Int,
    val tiles: Array<Array<TileType>>,
    val portals: List<ZonePortal>,
    val chests: List<ZoneChest>,
    val monsterSpawns: List<Triple<String, Int, Int>> // monsterId, tileX, tileY
)

data class QuestData(
    val id: String,
    val titleEn: String,
    val titleId: String,
    val descEn: String,
    val descId: String,
    val targetMonsterId: String,
    val targetCount: Int,
    val rewardGold: Int,
    val rewardXp: Int,
    val rewardItemId: String? = null
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.ID) titleId else titleEn
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.ID) descId else descEn
}

data class QuestProgress(
    val questId: String,
    val accepted: Boolean = false,
    val kills: Int = 0,
    val completed: Boolean = false
)

enum class ControlMode {
    JOYSTICK, TAP_TO_MOVE
}

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    ID("id", "Indonesia")
}

data class SettingsState(
    val bgmVolume: Int = 65,
    val sfxVolume: Int = 85,
    val autoAttack: Boolean = false,
    val showFps: Boolean = false,
    val vibration: Boolean = true,
    val controlMode: ControlMode = ControlMode.JOYSTICK,
    val language: AppLanguage = AppLanguage.ID
)

data class HeroStats(
    val maxHp: Int,
    val maxMp: Int,
    val maxSta: Int,
    val atk: Int,
    val mag: Int,
    val def: Int,
    val spd: Int,
    val critChance: Float
)

data class LanPeerState(
    val peerId: String,
    val name: String,
    val path: HeroPath,
    val skin: SkinTone,
    val hair: HairColor,
    val zoneId: ZoneId,
    val x: Float,
    val y: Float,
    val facing: Direction,
    val animState: PlayerAnimState
)

data class LanChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val isSystem: Boolean = false
)

enum class ActiveModal {
    NONE,
    PAUSE,
    INVENTORY,
    SKILL_TREE,
    CRAFTING,
    SETTINGS,
    DIALOGUE,
    BESTIARY,
    CHAT,
    GAME_OVER
}

enum class AppScreen {
    MAIN_MENU,
    GAME
}
