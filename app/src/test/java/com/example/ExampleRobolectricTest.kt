package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.IronFightDatabase
import com.example.engine.GameUiState
import com.example.model.AppLanguage
import com.example.model.CharacterAppearance
import com.example.model.Direction
import com.example.model.GameCatalog
import com.example.model.HeroPath
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.model.HairColor
import com.example.model.ZoneId
import com.example.network.LanCoopManager
import com.example.ui.screens.BestiaryScreen
import com.example.ui.screens.CreditsAboutScreen
import com.example.ui.theme.IronFightTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fase13_appContextAndCatalogV110() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("IRON FIGHT", appName)
        assertEquals("1.1.0", BuildConfig.VERSION_NAME)
        assertEquals(75, GameCatalog.items.size)
        assertEquals(24, GameCatalog.skills.size)
        assertEquals(18, GameCatalog.monsters.size)
        assertEquals(9, GameCatalog.zones.size)
    }

    @Test
    fun fase13_legacySaveV1011MigrationToV6() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "legacy_v1011_regression_test.db"
        context.deleteDatabase(dbName)

        // Create authentic v1.0.11 (DB version 1) tables & insert a legacy save row
        val helper = object : SQLiteOpenHelper(context, dbName, null, 1) {
            override fun onCreate(db: SQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS save_slots (
                        id INTEGER NOT NULL PRIMARY KEY,
                        heroName TEXT NOT NULL,
                        pathId TEXT NOT NULL,
                        skinId INTEGER NOT NULL,
                        hairId TEXT NOT NULL,
                        level INTEGER NOT NULL,
                        xp INTEGER NOT NULL,
                        skillPoints INTEGER NOT NULL,
                        gold INTEGER NOT NULL,
                        hp INTEGER NOT NULL,
                        mp INTEGER NOT NULL,
                        sta INTEGER NOT NULL,
                        zoneId TEXT NOT NULL,
                        posX REAL NOT NULL,
                        posY REAL NOT NULL,
                        inventoryJson TEXT NOT NULL,
                        equipmentJson TEXT NOT NULL,
                        unlockedSkillsJson TEXT NOT NULL,
                        equippedSkillsJson TEXT NOT NULL,
                        questsJson TEXT NOT NULL,
                        openedChestsJson TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS settings (
                        id INTEGER NOT NULL PRIMARY KEY,
                        bgmVolume INTEGER NOT NULL,
                        sfxVolume INTEGER NOT NULL,
                        autoAttack INTEGER NOT NULL,
                        showFps INTEGER NOT NULL,
                        vibration INTEGER NOT NULL,
                        controlMode TEXT NOT NULL,
                        language TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO save_slots VALUES (
                        1, 'AldenLegacy', 'sword', 1, 'brown', 7, 45, 3, 880,
                        180, 55, 110, 'grassland_ars', 368.0, 320.0,
                        '[{"id":"health_potion","qty":4}]',
                        '{"weapon":"steel_sword"}',
                        '["sw_slash"]',
                        '["sw_slash","","",""]',
                        '[]', '[]', 1700000000000
                    )
                    """.trimIndent()
                )
                db.execSQL("INSERT INTO settings VALUES (1, 70, 80, 0, 0, 1, 'JOYSTICK', 'id')")
            }

            override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        }
        helper.writableDatabase.close()

        val roomDb = Room.databaseBuilder(context, IronFightDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .addMigrations(
                IronFightDatabase.MIGRATION_1_2,
                IronFightDatabase.MIGRATION_2_3,
                IronFightDatabase.MIGRATION_3_4,
                IronFightDatabase.MIGRATION_4_5,
                IronFightDatabase.MIGRATION_5_6
            )
            .build()

        try {
            val loaded = roomDb.saveDao().getSaveOnce()
            assertNotNull("Legacy v1.0.11 save row must load after v1->v6 migration", loaded)
            assertEquals("AldenLegacy", loaded!!.heroName)
            assertEquals(7, loaded.level)
            assertEquals(880, loaded.gold)
            assertEquals("{}", loaded.storyFlagsJson)
            assertEquals("[]", loaded.viewedChaptersJson)
            assertEquals(1, loaded.currentDungeonFloor)
            assertEquals(0, loaded.highestDungeonFloor)
            assertEquals(ZoneId.FOREST.id, loaded.dungeonReturnZone)
        } finally {
            roomDb.close()
            File(context.getDatabasePath(dbName).path).delete()
        }
    }

    @Test
    fun fase13_lanCoopHostJoinAndPositionSync() {
        val host = LanCoopManager()
        val client = LanCoopManager()
        try {
            host.hostRoom("QA Tavern")
            Thread.sleep(250L)
            ShadowLooper.idleMainLooper()

            var connected = false
            client.joinRoom("127.0.0.1", onConnected = { connected = true })
            val deadline = System.currentTimeMillis() + 4000L
            while (!connected && System.currentTimeMillis() < deadline) {
                ShadowLooper.idleMainLooper()
                Thread.sleep(50L)
            }
            ShadowLooper.idleMainLooper()
            assertTrue(
                "Client must connect to Host LAN socket (host='${host.status.value.statusMessage}', client='${client.status.value.statusMessage}')",
                connected
            )

            // Host & client exchange positions and zone state
            host.sendPlayerState(
                name = "HostHero", path = HeroPath.SWORD, skin = SkinTone.SKIN_1, hair = HairColor.BROWN,
                zoneId = ZoneId.FOREST, x = 420f, y = 260f, facing = Direction.RIGHT,
                animState = PlayerAnimState.WALK, appearance = CharacterAppearance()
            )
            client.sendPlayerState(
                name = "ClientMage", path = HeroPath.MAGIC, skin = SkinTone.SKIN_2, hair = HairColor.AZURE,
                zoneId = ZoneId.FOREST, x = 512f, y = 304f, facing = Direction.LEFT,
                animState = PlayerAnimState.CAST, appearance = CharacterAppearance()
            )
            host.sendChat("HostHero", "Siap lawan bos!")

            val syncDeadline = System.currentTimeMillis() + 3000L
            while ((host.peers.value.isEmpty() || client.peers.value.isEmpty() || client.chatMessages.value.none { it.text.contains("Siap") }) &&
                System.currentTimeMillis() < syncDeadline
            ) {
                ShadowLooper.idleMainLooper()
                Thread.sleep(50L)
            }

            val peerSeenByHost = host.peers.value.values.firstOrNull()
            val peerSeenByClient = client.peers.value.values.firstOrNull()
            assertNotNull("Host must receive Client position state", peerSeenByHost)
            assertNotNull("Client must receive Host position state", peerSeenByClient)
            assertEquals("ClientMage", peerSeenByHost!!.name)
            assertEquals(ZoneId.FOREST, peerSeenByHost.zoneId)
            assertEquals(512f, peerSeenByHost.x, 0.1f)
            assertEquals("HostHero", peerSeenByClient!!.name)
            assertEquals(420f, peerSeenByClient.x, 0.1f)
            assertTrue(client.chatMessages.value.any { it.text == "Siap lawan bos!" })
        } finally {
            client.disconnect()
            host.disconnect()
        }
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land")
    fun fase13_smallLandscapeUiRendersWithoutOverlap() {
        composeRule.setContent {
            IronFightTheme {
                CreditsAboutScreen(language = AppLanguage.ID, onClose = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("credits_close_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("credits_community_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("credits_whatsapp_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1024dp-h600dp-land")
    fun fase13_largeTabletLandscapeUiRendersCleanly() {
        composeRule.setContent {
            IronFightTheme {
                BestiaryScreen(state = GameUiState(), onClose = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("credits_close_btn").assertDoesNotExist()
    }
}
