package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.*
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "save_slots")
data class SaveSlotEntity(
    @PrimaryKey val id: Int = 1,
    val heroName: String,
    val pathId: String,
    val skinId: Int,
    val hairId: String,
    val level: Int,
    val xp: Int,
    val skillPoints: Int,
    val gold: Int,
    val hp: Int,
    val mp: Int,
    val sta: Int,
    val zoneId: String,
    val posX: Float,
    val posY: Float,
    val inventoryJson: String,
    val equipmentJson: String,
    val unlockedSkillsJson: String,
    val equippedSkillsJson: String,
    val questsJson: String,
    val openedChestsJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val bgmVolume: Int = 65,
    val sfxVolume: Int = 85,
    val autoAttack: Boolean = false,
    val showFps: Boolean = false,
    val vibration: Boolean = true,
    val controlMode: String = ControlMode.JOYSTICK.name,
    val language: String = AppLanguage.ID.code
)

@Dao
interface SaveDao {
    @Query("SELECT * FROM save_slots WHERE id = 1")
    fun observeSave(): Flow<SaveSlotEntity?>

    @Query("SELECT * FROM save_slots WHERE id = 1")
    suspend fun getSaveOnce(): SaveSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGame(entity: SaveSlotEntity)

    @Query("DELETE FROM save_slots WHERE id = 1")
    suspend fun deleteSave()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1")
    fun observeSettings(): Flow<SettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(entity: SettingsEntity)
}

@Database(
    entities = [SaveSlotEntity::class, SettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class IronFightDatabase : RoomDatabase() {
    abstract fun saveDao(): SaveDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: IronFightDatabase? = null

        fun getInstance(context: Context): IronFightDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IronFightDatabase::class.java,
                    "iron_fight_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class GameRepository(private val db: IronFightDatabase) {
    val saveFlow: Flow<SaveSlotEntity?> = db.saveDao().observeSave()
    val settingsFlow: Flow<SettingsEntity?> = db.settingsDao().observeSettings()

    suspend fun getSaveOnce(): SaveSlotEntity? = db.saveDao().getSaveOnce()

    suspend fun saveSettings(state: SettingsState) {
        db.settingsDao().saveSettings(
            SettingsEntity(
                id = 1,
                bgmVolume = state.bgmVolume,
                sfxVolume = state.sfxVolume,
                autoAttack = state.autoAttack,
                showFps = state.showFps,
                vibration = state.vibration,
                controlMode = state.controlMode.name,
                language = state.language.code
            )
        )
    }

    suspend fun saveGameState(
        heroName: String,
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        level: Int,
        xp: Int,
        skillPoints: Int,
        gold: Int,
        hp: Int,
        mp: Int,
        sta: Int,
        zoneId: ZoneId,
        posX: Float,
        posY: Float,
        inventory: List<InventoryEntry>,
        equipment: EquipmentLoadout,
        unlockedSkills: Set<String>,
        equippedSkills: List<String?>,
        quests: Map<String, QuestProgress>,
        openedChests: Set<String>
    ) {
        val invArr = JSONArray().apply {
            inventory.forEach { entry ->
                put(JSONObject().apply {
                    put("id", entry.itemId)
                    put("qty", entry.quantity)
                })
            }
        }
        val eqObj = JSONObject().apply {
            put("weapon", equipment.weaponId ?: "")
            put("armor", equipment.armorId ?: "")
            put("helm", equipment.helmId ?: "")
            put("boots", equipment.bootsId ?: "")
            put("ring1", equipment.ring1Id ?: "")
            put("ring2", equipment.ring2Id ?: "")
            put("amulet", equipment.amuletId ?: "")
        }
        val unlockedArr = JSONArray().apply { unlockedSkills.forEach { put(it) } }
        val equippedArr = JSONArray().apply { equippedSkills.forEach { put(it ?: "") } }
        val questsArr = JSONArray().apply {
            quests.values.forEach { q ->
                put(JSONObject().apply {
                    put("id", q.questId)
                    put("acc", q.accepted)
                    put("kills", q.kills)
                    put("done", q.completed)
                })
            }
        }
        val chestsArr = JSONArray().apply { openedChests.forEach { put(it) } }

        db.saveDao().saveGame(
            SaveSlotEntity(
                id = 1,
                heroName = heroName,
                pathId = path.id,
                skinId = skin.id,
                hairId = hair.id,
                level = level,
                xp = xp,
                skillPoints = skillPoints,
                gold = gold,
                hp = hp,
                mp = mp,
                sta = sta,
                zoneId = zoneId.id,
                posX = posX,
                posY = posY,
                inventoryJson = invArr.toString(),
                equipmentJson = eqObj.toString(),
                unlockedSkillsJson = unlockedArr.toString(),
                equippedSkillsJson = equippedArr.toString(),
                questsJson = questsArr.toString(),
                openedChestsJson = chestsArr.toString(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun parseSettings(entity: SettingsEntity?): SettingsState {
        if (entity == null) return SettingsState()
        return SettingsState(
            bgmVolume = entity.bgmVolume,
            sfxVolume = entity.sfxVolume,
            autoAttack = entity.autoAttack,
            showFps = entity.showFps,
            vibration = entity.vibration,
            controlMode = runCatching { ControlMode.valueOf(entity.controlMode) }.getOrDefault(ControlMode.JOYSTICK),
            language = if (entity.language == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.ID
        )
    }

    fun parseInventory(json: String): List<InventoryEntry> = runCatching {
        val arr = JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(InventoryEntry(obj.getString("id"), obj.getInt("qty")))
            }
        }
    }.getOrDefault(emptyList())

    fun parseEquipment(json: String): EquipmentLoadout = runCatching {
        val obj = JSONObject(json)
        EquipmentLoadout(
            weaponId = obj.optString("weapon").ifEmpty { null },
            armorId = obj.optString("armor").ifEmpty { null },
            helmId = obj.optString("helm").ifEmpty { null },
            bootsId = obj.optString("boots").ifEmpty { null },
            ring1Id = obj.optString("ring1").ifEmpty { null },
            ring2Id = obj.optString("ring2").ifEmpty { null },
            amuletId = obj.optString("amulet").ifEmpty { null }
        )
    }.getOrDefault(EquipmentLoadout())

    fun parseStringSet(json: String): Set<String> = runCatching {
        val arr = JSONArray(json)
        buildSet {
            for (i in 0 until arr.length()) {
                val s = arr.getString(i)
                if (s.isNotEmpty()) add(s)
            }
        }
    }.getOrDefault(emptySet())

    fun parseEquippedSkills(json: String): List<String?> = runCatching {
        val arr = JSONArray(json)
        List(4) { i ->
            if (i < arr.length()) arr.getString(i).ifEmpty { null } else null
        }
    }.getOrDefault(listOf(null, null, null, null))

    fun parseQuests(json: String): Map<String, QuestProgress> = runCatching {
        val arr = JSONArray(json)
        buildMap {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val q = QuestProgress(
                    questId = o.getString("id"),
                    accepted = o.optBoolean("acc", false),
                    kills = o.optInt("kills", 0),
                    completed = o.optBoolean("done", false)
                )
                put(q.questId, q)
            }
        }
    }.getOrDefault(emptyMap())
}
