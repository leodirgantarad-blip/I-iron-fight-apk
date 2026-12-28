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
    val bonusMp: Int,
    val bonusSpd: Int = 0,
    val bonusCrit: Float = 0f,
    val attackCooldownSec: Float = 0.36f,
    val isRanged: Boolean = false
) {
    SWORD("sword", "Sword Path", "Jalur Pedang", 8, 2, 5, 40, 10),
    MAGIC("magic", "Magic Path", "Jalur Sihir", 2, 10, 2, 15, 50, isRanged = true),
    SUPPORT("support", "Support Path", "Jalur Pendukung", 4, 6, 4, 30, 35),
    ASSASSIN("assassin", "Assassin", "Assassin", 7, 2, 2, 20, 20, bonusSpd = 24, bonusCrit = 0.18f, attackCooldownSec = 0.30f),
    ARCHER("archer", "Archer", "Pemanah", 6, 3, 3, 25, 25, bonusSpd = 14, bonusCrit = 0.10f, attackCooldownSec = 0.34f, isRanged = true),
    BANDIT("bandit", "Bandit", "Bandit", 6, 1, 3, 30, 15, bonusSpd = 16, bonusCrit = 0.12f, attackCooldownSec = 0.25f),
    ROYAL_GUARD("royal_guard", "Royal Guard", "Penjaga Kerajaan", 5, 2, 14, 80, 20, bonusSpd = -5, bonusCrit = 0.04f, attackCooldownSec = 0.40f)
}

enum class CharacterGender(val id: String, val labelEn: String, val labelId: String) {
    MALE("male", "Male", "Laki-laki"),
    FEMALE("female", "Female", "Perempuan");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
}

enum class CreationMode(val id: String, val labelEn: String, val labelId: String) {
    PREMADE("premade", "Pre-Made", "Karakter Jadi"),
    PED_CUSTOM("ped", "Ped (Custom)", "Ped (Kustom)");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
}

enum class SkinTone(val id: Int, val light: Int, val mid: Int, val shadow: Int, val labelEn: String, val labelId: String) {
    SKIN_1(1, 0xFFFCE2C8.toInt(), 0xFFE8BE98.toInt(), 0xFFC29064.toInt(), "Fair", "Cerah"),
    SKIN_2(2, 0xFFF2CFA4.toInt(), 0xFFD09F6A.toInt(), 0xFFA17242.toInt(), "Warm", "Hangat"),
    SKIN_3(3, 0xFF9C724E.toInt(), 0xFF744F33.toInt(), 0xFF4D311E.toInt(), "Deep", "Gelap"),
    SKIN_4(4, 0xFFFFEBDC.toInt(), 0xFFF2C9AE.toInt(), 0xFFC8997B.toInt(), "Porcelain", "Porselen"),
    SKIN_5(5, 0xFFD9A36E.toInt(), 0xFFB07845.toInt(), 0xFF835229.toInt(), "Tan", "Sawo Matang"),
    SKIN_6(6, 0xFF6B4833.toInt(), 0xFF4B2F20.toInt(), 0xFF2D1B11.toInt(), "Ebony", "Eboni")
}

enum class HairStyle(val id: String, val labelEn: String, val labelId: String) {
    SHORT("short", "Short", "Pendek"),
    SPIKY("spiky", "Spiky", "Runcing"),
    LONG("long", "Long", "Panjang"),
    PONYTAIL("ponytail", "Ponytail", "Kuncir"),
    BRAIDED("braided", "Braided", "Kepang");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
}

enum class HairColor(val id: String, val light: Int, val shadow: Int) {
    BROWN("brown", 0xFF6B4A2E.toInt(), 0xFF4A2F1A.toInt()),
    BLACK("black", 0xFF2A2018.toInt(), 0xFF1A0F05.toInt()),
    BLONDE("blonde", 0xFFE8D4A2.toInt(), 0xFFB8951A.toInt()),
    RED("red", 0xFFC43A1A.toInt(), 0xFF8B2E2E.toInt()),
    WHITE("white", 0xFFF5F0E5.toInt(), 0xFFB0B0B0.toInt()),
    AZURE("azure", 0xFF4CA8E8.toInt(), 0xFF1F5D99.toInt()),
    EMERALD("emerald", 0xFF52B765.toInt(), 0xFF276B3B.toInt())
}

enum class OutfitStyle(
    val id: String,
    val labelEn: String,
    val labelId: String,
    val lightHex: Int,
    val midHex: Int,
    val darkHex: Int
) {
    DEFAULT("default", "Role Default", "Bawaan Role", 0, 0, 0),
    AZURE_COAT("azure_coat", "Azure Tunic", "Jubah Biru", 0xFF4F8FD6.toInt(), 0xFF2B5EA3.toInt(), 0xFF1A3A6B.toInt()),
    CRIMSON_CLOAK("crimson_cloak", "Crimson Guard", "Jubah Merah", 0xFFE05248.toInt(), 0xFFA82C26.toInt(), 0xFF6B1816.toInt()),
    FOREST_RANGER("forest_ranger", "Forest Mantle", "Mantel Rimba", 0xFF59B356.toInt(), 0xFF337A34.toInt(), 0xFF1E4D22.toInt()),
    ROYAL_GOLD("royal_gold", "Golden Tabard", "Tabard Emas", 0xFFF5CC4C.toInt(), 0xFFC7921E.toInt(), 0xFF7D5412.toInt()),
    SHADOW_GARB("shadow_garb", "Obsidian Garb", "Zirah Gelap", 0xFF736D85.toInt(), 0xFF423D52.toInt(), 0xFF242030.toInt());

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
}

enum class HeroAccessory(val id: String, val labelEn: String, val labelId: String) {
    NONE("none", "None", "Polos"),
    HEADBAND("headband", "Gold Circlet", "Ikat Kepala"),
    SCARF("scarf", "Traveler Scarf", "Syal"),
    SHOULDER_GUARD("pauldron", "Gold Pauldron", "Pelindung Bahu"),
    GLASSES("glasses", "Glasses", "Kacamata"),
    CAPE("cape", "Hero Cape", "Jubah");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
}

data class CharacterAppearance(
    val gender: CharacterGender = CharacterGender.MALE,
    val hairStyle: HairStyle = HairStyle.SHORT,
    val outfitStyle: OutfitStyle = OutfitStyle.DEFAULT,
    val accessory: HeroAccessory = HeroAccessory.NONE
) {
    fun cacheKey(): String = "${gender.id}_${hairStyle.id}_${outfitStyle.id}_${accessory.id}"
}

data class PremadeHeroPreset(
    val id: String,
    val nameEn: String,
    val nameId: String,
    val defaultHeroName: String,
    val path: HeroPath,
    val skin: SkinTone,
    val hair: HairColor,
    val appearance: CharacterAppearance,
    val descEn: String,
    val descId: String
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.ID) descId else descEn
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
    RATAKIA("dungeon_ratakia", "Ratakia Citadel", "Kota Benteng Ratakia", "Ancient Stone Keep & Ruins", "Benteng & Reruntuhan Kuno", false),
    RAPAN("desert_rapan", "Rapan Oasis", "Kota Oasis Rapan", "Sun-Scorched Dunes & Bazaar", "Bazar & Bukit Pasir Membara", false),
    RIKARISU("demon_rikarisu", "Rikarisu Bastion", "Bastion Rikarisu", "Obsidian Demon Borderlands", "Perbatasan Iblis Obsidian", false),
    ROA("fortress_roa", "Roa Fortress", "Benteng Roa", "Citadel of the Final Clash", "Benteng Pertempuran Akhir", false),
    FOREST("biome_forest", "Whispering Forest", "Hutan Rimba", "Wolves, Goblins & Orc Wilds", "Hutan Serigala, Goblin & Orc", false),
    BEACH("biome_beach", "Azure Coast", "Pantai Biru", "Wooden Pier & Ocean Waves", "Dermaga Kayu & Ombak Biru", false),
    ENDLESS_DUNGEON("endless_dungeon", "Endless Dungeon", "Dungeon Tanpa Batas", "Infinite Abyssal Labyrinth", "Labirin Abadi Tanpa Ujung", false);

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.ID) subtitleId else subtitleEn
}

enum class TileType {
    GRASS, GRASS_FLOWER, DIRT_PATH, STONE_PATH, TREE, ROCK, WATER, SHORELINE_WATER, WOODEN_DOCK, BRIDGE,
    HOUSE_WALL, HOUSE_ROOF, HOUSE_DOOR, FENCE, SIGNPOST, GRAND_GATE,
    FOREST_FLOOR, BEACH_SAND, MARKET_STALL,
    INTERIOR_FLOOR, INTERIOR_WALL, INTERIOR_RUG, TABLE_CHAIR, BED, ANVIL_FORGE,
    CITY_PLAZA, CITY_BRICK, MAGIC_PILLAR, BOOKSHELF, SHOP_COUNTER, GUILD_EMBLEM,
    DUNGEON_FLOOR, DUNGEON_WALL, TORCH, STAIRS, CHEST_CLOSED, CHEST_OPEN, SPIKE_TRAP, PORTAL,
    SAND, DUNE, CACTUS, OASIS, DESERT_TENT, BONES,
    DEMON_GROUND, OBSIDIAN_WALL, FIRE_CRACK, DEMON_ALTAR,
    FORTRESS_FLOOR, FORTRESS_WALL, IRON_GATE, BANNER, CANNON
}

enum class NpcRace(val id: String, val labelEn: String, val labelId: String) {
    HUMAN("human", "Human", "Manusia"),
    ELF("elf", "Elf", "Elf"),
    DEMON("demon", "Demon", "Iblis"),
    BEASTMAN("beastman", "Beastman", "Beastman");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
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
    val isCitizen: Boolean = false,
    val interiorId: String? = null,
    val activePhases: Set<TimePhase> = TimePhase.entries.toSet(),
    val race: NpcRace = NpcRace.HUMAN
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
    fun role(lang: AppLanguage): String = if (lang == AppLanguage.ID) roleId else roleEn
    fun dialogue(lang: AppLanguage): List<String> = if (lang == AppLanguage.ID) dialogueId else dialogueEn
    fun isAvailableAt(phase: TimePhase): Boolean = phase in activePhases
}

data class DerenDestination(
    val zoneId: ZoneId,
    val spawnTileX: Int,
    val spawnTileY: Int,
    val durationSec: Float,
    val descEn: String,
    val descId: String
)

data class HorseTravelState(
    val fromZone: ZoneId,
    val toZone: ZoneId,
    val targetTileX: Int,
    val targetTileY: Int,
    val durationSec: Float,
    val elapsedSec: Float = 0f
)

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

enum class EnemyAnimState(val frameCount: Int) {
    IDLE(4),
    WALK(4),
    ATTACK(4),
    HIT(2)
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
    val animState: EnemyAnimState = EnemyAnimState.IDLE,
    val stateTimer: Float = 0f,
    val attackCooldown: Float = 0f,
    val telegraphTimer: Float = 0f,
    val telegraphMax: Float = 0.5f,
    val telegraphX: Float = 0f,
    val telegraphY: Float = 0f,
    val attackSwingTimer: Float = 0f,
    val hurtFlash: Float = 0f,
    val bossPhase: Int = 1,
    val isDead: Boolean = false,
    val respawnTimer: Float = 0f
)

data class ActiveVfx(
    val id: String,
    val type: String, // slash, fireball, impact, heal, buff, level_up, dodge_dust, portal, earth_shatter, lightning, water_burst, wind_vortex, fire_burst, dark_nova, holy_ray
    val x: Float,
    val y: Float,
    val dir: Direction = Direction.DOWN,
    val timer: Float = 0f,
    val duration: Float = 0.45f
)

enum class ParticleShape {
    SQUARE,
    STREAK,
    LIGHTNING_BRANCH,
    SMOKE,
    SPARK_CROSS
}

data class PixelParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float = 0f,
    val drag: Float = 0.92f,
    val sizePx: Float = 2.5f,
    val color: Color,
    val outlineColor: Color? = null,
    val shape: ParticleShape = ParticleShape.SQUARE,
    val life: Float,
    val maxLife: Float,
    val endX: Float = 0f,
    val endY: Float = 0f,
    val spinRate: Float = 0f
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

data class BuildingDoor(
    val buildingId: String,
    val tileX: Int,
    val tileY: Int,
    val nameEn: String,
    val nameId: String
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
}

data class InteriorMap(
    val buildingId: String,
    val nameEn: String,
    val nameId: String,
    val width: Int,
    val height: Int,
    val tiles: Array<Array<TileType>>,
    val exitTileX: Int,
    val exitTileY: Int,
    val spawnTileX: Int,
    val spawnTileY: Int,
    val chests: List<ZoneChest> = emptyList()
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ID) nameId else nameEn
}

data class ZoneMap(
    val zoneId: ZoneId,
    val width: Int,
    val height: Int,
    val tiles: Array<Array<TileType>>,
    val portals: List<ZonePortal>,
    val chests: List<ZoneChest>,
    val monsterSpawns: List<Triple<String, Int, Int>>, // monsterId, tileX, tileY
    val doors: List<BuildingDoor> = emptyList()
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
    val rewardItemId: String? = null,
    val chapter: Int = 1,
    val isMainQuest: Boolean = true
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

enum class EffectQuality(val labelEn: String, val labelId: String) {
    HIGH("High", "Tinggi"),
    VERY_HIGH("Very High", "Sangat Tinggi"),
    MEDIUM("Medium", "Sedang"),
    LOW("Low", "Rendah")
}

enum class HudElementId {
    PAUSE_STATS,
    MINIMAP,
    JOYSTICK,
    QUICK_MENU,
    INTERACT,
    SKILL_0,
    SKILL_1,
    SKILL_2,
    SKILL_3,
    POTION,
    DODGE,
    ATTACK
}

data class HudOffset(
    val xDp: Float = 0f,
    val yDp: Float = 0f
)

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
    val language: AppLanguage = AppLanguage.ID,
    val effectQuality: EffectQuality = EffectQuality.HIGH,
    val hudOffsets: Map<String, HudOffset> = emptyMap()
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
    val animState: PlayerAnimState,
    val appearance: CharacterAppearance = CharacterAppearance()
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
    GAME_OVER,
    QUEST_LOG,
    CUTSCENE
}

enum class AppScreen {
    MAIN_MENU,
    CHARACTER_CREATION,
    GAME
}

enum class TimePhase(val labelEn: String, val labelId: String) {
    PAGI("Morning", "Pagi"),
    SIANG("Day", "Siang"),
    SORE("Dusk", "Sore"),
    MALAM("Night", "Malam"),
    TENGAH_MALAM("Midnight", "Tengah Malam");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
}

object WorldTimeConfig {
    // Single constant controlling real-time seconds per Day/Night phase (3600f = 1 hour per phase, 5 hours full cycle).
    const val PHASE_DURATION_SECONDS: Float = 3600f
    const val PHASE_COUNT: Int = 5
    const val FULL_CYCLE_SECONDS: Float = PHASE_DURATION_SECONDS * PHASE_COUNT
    const val DEFAULT_START_TIME_SECONDS: Float = 900f // Start 15 min into Morning (Pagi)
}

object WorldTimeHelper {
    private data class RgbaTint(val r: Float, val g: Float, val b: Float, val a: Float)

    private val phaseAnchors = listOf(
        RgbaTint(1.00f, 0.90f, 0.44f, 0.14f), // PAGI: soft warm yellow
        RgbaTint(1.00f, 0.98f, 0.90f, 0.02f), // SIANG: bright clear daylight
        RgbaTint(1.00f, 0.45f, 0.15f, 0.27f), // SORE: sunset orange
        RgbaTint(0.06f, 0.13f, 0.34f, 0.48f), // MALAM: deep night blue
        RgbaTint(0.02f, 0.03f, 0.10f, 0.65f)  // TENGAH_MALAM: darkest midnight
    )

    fun normalizeTime(timeSeconds: Float): Float {
        val full = WorldTimeConfig.FULL_CYCLE_SECONDS
        val rem = timeSeconds % full
        return if (rem < 0f) rem + full else rem
    }

    fun advanceTime(timeSeconds: Float, deltaSeconds: Float): Float =
        normalizeTime(normalizeTime(timeSeconds) + deltaSeconds.coerceAtLeast(0f))

    fun currentPhase(timeSeconds: Float): TimePhase {
        val norm = normalizeTime(timeSeconds)
        val idx = (norm / WorldTimeConfig.PHASE_DURATION_SECONDS).toInt().coerceIn(0, WorldTimeConfig.PHASE_COUNT - 1)
        return TimePhase.entries[idx]
    }

    fun formatClockLabel(timeSeconds: Float): String {
        val norm = normalizeTime(timeSeconds)
        val totalMinutesInDay = ((norm / WorldTimeConfig.FULL_CYCLE_SECONDS) * 24f * 60f).toInt()
        val shiftedMinutes = (6 * 60 + totalMinutesInDay) % (24 * 60)
        val h = shiftedMinutes / 60
        val m = shiftedMinutes % 60
        return "%02d:%02d".format(h, m)
    }

    fun computeLightingOverlay(timeSeconds: Float, isIndoor: Boolean = false): Color {
        val norm = normalizeTime(timeSeconds)
        val phaseFloat = norm / WorldTimeConfig.PHASE_DURATION_SECONDS
        // Anchor each phase's pure color around its midpoint (p + 0.5) and smoothstep across phase boundaries
        val shiftedRaw = (phaseFloat - 0.5f) % 5f
        val shifted = if (shiftedRaw < 0f) shiftedRaw + 5f else shiftedRaw
        val idx0 = shifted.toInt().coerceIn(0, 4)
        val idx1 = (idx0 + 1) % 5
        val frac = (shifted - idx0).coerceIn(0f, 1f)
        val window = ((frac - 0.18f) / 0.64f).coerceIn(0f, 1f)
        val t = window * window * (3f - 2f * window)

        val c0 = phaseAnchors[idx0]
        val c1 = phaseAnchors[idx1]
        val r = c0.r + (c1.r - c0.r) * t
        val g = c0.g + (c1.g - c0.g) * t
        val b = c0.b + (c1.b - c0.b) * t
        val baseA = c0.a + (c1.a - c0.a) * t
        val finalA = if (isIndoor) (baseA * 0.28f).coerceAtMost(0.18f) else baseA
        return Color(red = r, green = g, blue = b, alpha = finalA)
    }
}

object EconomyHelper {
    const val MAX_INVENTORY_SLOTS = 40

    fun canSell(item: GameItem): Boolean =
        item.category != ItemCategory.QUEST && item.price > 0

    fun sellUnitPrice(item: GameItem): Int {
        if (!canSell(item)) return 0
        return (item.price * 0.5f).toInt().coerceAtLeast(1)
    }

    fun defaultStockForItem(item: GameItem): Int = when {
        item.category == ItemCategory.CONSUMABLE -> when (item.rarity) {
            Rarity.COMMON -> 20
            Rarity.UNCOMMON -> 12
            Rarity.RARE -> 8
            Rarity.EPIC -> 5
            Rarity.LEGENDARY -> 3
        }
        item.category == ItemCategory.MATERIAL -> 10
        else -> when (item.rarity) {
            Rarity.COMMON -> 5
            Rarity.UNCOMMON -> 4
            Rarity.RARE -> 3
            Rarity.EPIC -> 2
            Rarity.LEGENDARY -> 1
        }
    }

    data class ShopTransactionResult(
        val success: Boolean,
        val gold: Int,
        val inventory: List<InventoryEntry>,
        val remainingStock: Int,
        val errorReason: String? = null
    )

    fun executeBuy(
        currentGold: Int,
        inventory: List<InventoryEntry>,
        item: GameItem,
        quantity: Int,
        availableStock: Int
    ): ShopTransactionResult {
        if (quantity <= 0) {
            return ShopTransactionResult(false, currentGold, inventory, availableStock, "invalid_qty")
        }
        if (availableStock < quantity) {
            return ShopTransactionResult(false, currentGold, inventory, availableStock, "insufficient_stock")
        }
        val totalCostLong = item.price.toLong() * quantity.toLong()
        if (item.price <= 0 || totalCostLong > currentGold.toLong() || currentGold - totalCostLong.toInt() < 0) {
            return ShopTransactionResult(false, currentGold, inventory, availableStock, "insufficient_gold")
        }
        val existingIdx = inventory.indexOfFirst { it.itemId == item.id }
        val needsNewSlot = !item.stackable || existingIdx < 0
        if (needsNewSlot && inventory.size >= MAX_INVENTORY_SLOTS) {
            return ShopTransactionResult(false, currentGold, inventory, availableStock, "bag_full")
        }
        val updatedInv = inventory.toMutableList()
        if (item.stackable && existingIdx >= 0) {
            val cur = updatedInv[existingIdx]
            updatedInv[existingIdx] = cur.copy(quantity = cur.quantity + quantity)
        } else {
            updatedInv.add(InventoryEntry(item.id, quantity))
        }
        return ShopTransactionResult(
            success = true,
            gold = (currentGold - totalCostLong.toInt()).coerceAtLeast(0),
            inventory = updatedInv,
            remainingStock = availableStock - quantity
        )
    }

    fun executeSell(
        currentGold: Int,
        inventory: List<InventoryEntry>,
        item: GameItem,
        quantity: Int
    ): ShopTransactionResult {
        if (!canSell(item)) {
            return ShopTransactionResult(false, currentGold, inventory, 0, "quest_item_not_sellable")
        }
        if (quantity <= 0) {
            return ShopTransactionResult(false, currentGold, inventory, 0, "invalid_qty")
        }
        val owned = inventory.filter { it.itemId == item.id }.sumOf { it.quantity }
        if (owned < quantity) {
            return ShopTransactionResult(false, currentGold, inventory, 0, "insufficient_owned")
        }
        val earned = sellUnitPrice(item) * quantity
        var remainingToRemove = quantity
        val updatedInv = mutableListOf<InventoryEntry>()
        for (entry in inventory) {
            if (entry.itemId == item.id && remainingToRemove > 0) {
                if (entry.quantity <= remainingToRemove) {
                    remainingToRemove -= entry.quantity
                } else {
                    updatedInv.add(entry.copy(quantity = entry.quantity - remainingToRemove))
                    remainingToRemove = 0
                }
            } else {
                updatedInv.add(entry)
            }
        }
        return ShopTransactionResult(
            success = true,
            gold = currentGold + earned,
            inventory = updatedInv,
            remainingStock = 0
        )
    }
}

// =====================================================
// FASE 10: BRANCHING DIALOGUE, STORY FLAGS, & CUTSCENES
// =====================================================
data class DialogueChoice(
    val id: String,
    val labelEn: String,
    val labelId: String,
    val nextNodeId: String? = null,
    val setFlagKey: String? = null,
    val setFlagValue: String? = null,
    val acceptQuestId: String? = null,
    val grantGold: Int = 0,
    val grantItemId: String? = null,
    val openShop: Boolean = false,
    val openCrafting: Boolean = false,
    val dungeonAction: String? = null
) {
    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ID) labelId else labelEn
}

data class DialogueNode(
    val id: String,
    val textEn: String,
    val textId: String,
    val choices: List<DialogueChoice> = emptyList()
) {
    fun text(lang: AppLanguage): String = if (lang == AppLanguage.ID) textId else textEn
}

data class NpcDialogueTree(
    val npcId: String,
    val entryResolver: (storyFlags: Map<String, String>, quests: Map<String, QuestProgress>) -> String,
    val nodes: Map<String, DialogueNode>
)

data class CutsceneSlide(
    val sceneKey: String,
    val speakerEn: String,
    val speakerId: String,
    val narrationEn: String,
    val narrationId: String
) {
    fun speaker(lang: AppLanguage): String = if (lang == AppLanguage.ID) speakerId else speakerEn
    fun narration(lang: AppLanguage): String = if (lang == AppLanguage.ID) narrationId else narrationEn
}

data class ChapterCutscene(
    val chapter: Int,
    val titleEn: String,
    val titleId: String,
    val subtitleEn: String,
    val subtitleId: String,
    val slides: List<CutsceneSlide>
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.ID) titleId else titleEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.ID) subtitleId else subtitleEn
}

data class EffectiveQuestReward(
    val gold: Int,
    val xp: Int,
    val itemId: String?,
    val bonusItemId: String? = null,
    val bonusNoteEn: String? = null,
    val bonusNoteId: String? = null
) {
    fun bonusNote(lang: AppLanguage): String? = if (lang == AppLanguage.ID) bonusNoteId else bonusNoteEn
}

object StoryQuestHelper {
    const val MAX_CHAPTER = 4

    fun chapterForZone(zoneId: ZoneId): Int = when (zoneId) {
        ZoneId.ARS, ZoneId.FOREST, ZoneId.BEACH, ZoneId.ENDLESS_DUNGEON -> 1
        ZoneId.SHARIA -> 2
        ZoneId.RATAKIA, ZoneId.RAPAN -> 3
        ZoneId.RIKARISU, ZoneId.ROA -> 4
    }

    fun pendingCutsceneChapter(zoneId: ZoneId, viewedChapters: Set<Int>): Int? {
        if (zoneId == ZoneId.ENDLESS_DUNGEON) return null
        val chapter = chapterForZone(zoneId)
        return if (chapter !in viewedChapters) chapter else null
    }

    /**
     * Computes quest rewards taking saved branching dialogue flags into account
     * so player choices concretely affect subsequent quest payouts & bonus items.
     */
    fun effectiveQuestRewards(quest: QuestData, storyFlags: Map<String, String>): EffectiveQuestReward {
        var gold = quest.rewardGold
        var xp = quest.rewardXp
        var bonusItem: String? = null
        var noteEn: String? = null
        var noteId: String? = null

        when (quest.id) {
            "q_ars_slimes" -> {
                when (storyFlags["ars_stance"]) {
                    "mercenary" -> {
                        gold += 80
                        noteEn = "+80G Mercenary Pact"
                        noteId = "+80G Kesepakatan Bayaran"
                    }
                    "heroic" -> {
                        xp += 60
                        bonusItem = "health_potion"
                        noteEn = "+60 XP & Potion (Heroic Oath)"
                        noteId = "+60 XP & Ramuan (Janji Pahlawan)"
                    }
                }
            }
            "q_sharia_goblins" -> {
                when (storyFlags["sharia_strategy"]) {
                    "stealth" -> {
                        gold += 100
                        bonusItem = "ring_of_agi"
                        noteEn = "+100G & Agility Ring (Scout Intel)"
                        noteId = "+100G & Cincin Kelincahan (Info Pengintai)"
                    }
                    "vanguard" -> {
                        xp += 120
                        bonusItem = "stamina_potion"
                        noteEn = "+120 XP & Stamina Tonic (Vanguard)"
                        noteId = "+120 XP & Ramuan Stamina (Garda Depan)"
                    }
                }
            }
            "q_ratakia_boss" -> {
                when (storyFlags["korin_trust"]) {
                    "allied" -> {
                        gold += 200
                        bonusItem = "elixir"
                        noteEn = "+200G & Elixir (Korin's Pact)"
                        noteId = "+200G & Eliksir (Aliansi Korin)"
                    }
                }
                if (storyFlags["sharia_strategy"] == "stealth") {
                    gold += 150
                    noteEn = listOfNotNull(noteEn, "+150G Scout Bounty").joinToString(" • ")
                    noteId = listOfNotNull(noteId, "+150G Bonus Pengintai").joinToString(" • ")
                } else if (storyFlags["sharia_strategy"] == "vanguard") {
                    xp += 250
                    noteEn = listOfNotNull(noteEn, "+250 XP Vanguard Valor").joinToString(" • ")
                    noteId = listOfNotNull(noteId, "+250 XP Jasa Garda Depan").joinToString(" • ")
                }
            }
            "q_roa_finale" -> {
                if (storyFlags["ars_stance"] == "heroic" && storyFlags["korin_trust"] == "allied") {
                    gold += 500
                    bonusItem = "elixir"
                    noteEn = "+500G & Royal Elixir (True Alliance)"
                    noteId = "+500G & Eliksir Kerajaan (Aliansi Sejati)"
                }
            }
        }

        return EffectiveQuestReward(
            gold = gold,
            xp = xp,
            itemId = quest.rewardItemId,
            bonusItemId = bonusItem,
            bonusNoteEn = noteEn,
            bonusNoteId = noteId
        )
    }
}

// =====================================================
// FASE 11: EASTER EGG & ENDLESS DUNGEON SCALING HELPER
// =====================================================
object EndlessDungeonHelper {
    const val ACTION_ENTER_FLOOR_1 = "enter_floor_1"
    const val ACTION_RESUME_FLOOR = "resume_floor"

    /**
     * Scales HP, ATK, XP, and Gold unboundedly for any floor >= 1.
     */
    fun scaleMonsterForFloor(spec: MonsterSpec, floor: Int): MonsterSpec {
        val f = floor.coerceAtLeast(1)
        if (f == 1) return spec
        val tierStep = (f - 1) / 5
        val hpMult = 1.0 + (f - 1) * 0.28 + tierStep * 0.15
        val atkMult = 1.0 + (f - 1) * 0.18 + tierStep * 0.08
        val rewardMult = 1.0 + (f - 1) * 0.22
        return spec.copy(
            maxHp = (spec.maxHp * hpMult).toInt().coerceAtLeast(spec.maxHp + (f - 1)),
            atk = (spec.atk * atkMult).toInt().coerceAtLeast(spec.atk + (f - 1)),
            xpReward = (spec.xpReward * rewardMult).toInt().coerceAtLeast(spec.xpReward + (f - 1)),
            goldReward = (spec.goldReward * rewardMult).toInt().coerceAtLeast(spec.goldReward + (f - 1))
        )
    }

    /**
     * Monotonically increasing bonus rare/epic/legendary loot probability per floor.
     */
    fun rareLootChanceForFloor(floor: Int): Float {
        val f = floor.coerceAtLeast(1)
        return (1.0 - 0.80 * Math.pow(0.92, (f - 1).toDouble())).toFloat()
    }

    fun rareLootPoolForFloor(floor: Int): List<String> {
        val f = floor.coerceAtLeast(1)
        val pool = mutableListOf(
            "health_potion", "mana_potion", "magic_stone", "steel_ingot", "ring_of_str", "ring_of_agi"
        )
        if (f >= 4) {
            pool += listOf("hunters_bow", "steel_sword", "magic_staff", "chain_mail", "amulet_of_health", "tiger_pelt")
        }
        if (f >= 10) {
            pool += listOf("flame_sword", "enchanted_dagger", "enchanted_robe", "mask", "boots_of_speed", "elixir", "dragon_scale")
        }
        if (f >= 20) {
            pool += listOf("plate_armor", "fire_staff", "crown", "lucky_charm", "sword_god_fragment")
        }
        return pool
    }

    fun rollBonusRareDrop(
        floor: Int,
        rollFloat: Float,
        pickFloat: Float
    ): String? {
        if (rollFloat >= rareLootChanceForFloor(floor)) return null
        val pool = rareLootPoolForFloor(floor)
        if (pool.isEmpty()) return null
        // Shift selection probability toward rarer tail items on deeper floors
        val bias = (1.0f - (floor.coerceAtLeast(1) - 1) * 0.015f).coerceIn(0.45f, 1.0f)
        val biased = Math.pow(pickFloat.coerceIn(0f, 0.9999f).toDouble(), bias.toDouble()).toFloat()
        val idx = (biased * pool.size).toInt().coerceIn(0, pool.lastIndex)
        return pool[idx]
    }

    fun pickFloorMonsterIds(floor: Int): List<String> {
        val f = floor.coerceAtLeast(1)
        val count = (4 + f / 5).coerceAtMost(7)
        val basePool = when {
            f <= 2 -> listOf("slime", "forest_wolf", "goblin", "wild_boar")
            f <= 5 -> listOf("goblin", "orc_warrior", "poison_spider", "terminate_boar")
            f <= 9 -> listOf("orc_warrior", "red_leaf_tiger", "dark_mage", "poison_spider")
            f <= 14 -> listOf("dark_mage", "karentosaurus", "iron_golem", "red_leaf_tiger")
            else -> listOf("iron_golem", "red_dragon", "ancient_wyrm", "dark_mage")
        }
        val list = MutableList(count) { idx ->
            basePool[(f + idx) % basePool.size]
        }
        if (f % 5 == 0) {
            val bossId = if (f % 10 == 0) "laplace_fragment" else "gal_farion"
            list[list.lastIndex] = bossId
        }
        return list
    }

    val floorSpawnCoords: List<Pair<Int, Int>> = listOf(
        11 to 6,
        17 to 5,
        23 to 7,
        13 to 17,
        21 to 17,
        26 to 11,
        18 to 11
    )
}


