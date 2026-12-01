package com.example

import com.example.data.IronFightDatabase
import com.example.data.SaveSlotEntity
import com.example.engine.GameUiState
import com.example.engine.ParticleEmitter
import com.example.model.CharacterAppearance
import com.example.model.CharacterGender
import com.example.model.CommunityConfig
import com.example.model.CreationMode
import com.example.model.Direction
import com.example.model.EconomyHelper
import com.example.model.EffectQuality
import com.example.model.ElementType
import com.example.model.EndlessDungeonHelper
import com.example.model.EnemyAnimState
import com.example.model.GameCatalog
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.HeroAccessory
import com.example.model.HeroPath
import com.example.model.InventoryEntry
import com.example.model.ItemCategory
import com.example.model.NpcRace
import com.example.model.OutfitStyle
import com.example.model.ParticleShape
import com.example.model.SkillTier
import com.example.model.SkinTone
import com.example.model.StoryCatalog
import com.example.model.StoryQuestHelper
import com.example.model.TileType
import com.example.model.TimePhase
import com.example.model.WorldTimeConfig
import com.example.model.WorldTimeHelper
import com.example.model.ZoneId
import com.example.pixel.HudFrameStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogIntegrity_matchesArtBibleAndFase2() {
        assertEquals(75, GameCatalog.items.size)
        assertEquals(24, GameCatalog.skills.size)
        assertEquals(18, GameCatalog.monsters.size)
        assertEquals(9, GameCatalog.zones.size)
        assertEquals(13, GameCatalog.interiors.size)

        assertNotNull(GameCatalog.monsterMap["gal_farion"])
        assertNotNull(GameCatalog.monsterMap["laplace_fragment"])
        assertNotNull(GameCatalog.monsterMap["forest_wolf"])
        assertNotNull(GameCatalog.monsterMap["water_slime"])

        val cities = listOf(
            ZoneId.ARS, ZoneId.SHARIA, ZoneId.RATAKIA,
            ZoneId.RAPAN, ZoneId.RIKARISU, ZoneId.ROA
        )
        for (city in cities) {
            val map = GameCatalog.zones[city]!!
            assertTrue("City $city should have >= 2 enterable doors", map.doors.size >= 2)
            val hasGrandGate = map.tiles.any { row -> row.any { it == TileType.GRAND_GATE } }
            assertTrue("City $city should contain a GRAND_GATE", hasGrandGate)
            for (door in map.doors) {
                val interior = GameCatalog.interiors[door.buildingId]
                assertNotNull("Door ${door.buildingId} must resolve to InteriorMap", interior)
                assertEquals(TileType.HOUSE_DOOR, interior!!.tiles[interior.exitTileY][interior.exitTileX])
            }
        }

        // Verify new Forest biome spawns wolves, goblins, and orcs
        val forest = GameCatalog.zones[ZoneId.FOREST]!!
        val forestMonsterIds = forest.monsterSpawns.map { it.first }.toSet()
        assertTrue(forestMonsterIds.containsAll(setOf("forest_wolf", "goblin", "orc_warrior")))

        // Verify new Beach biome has wooden dock, shoreline water, and water slimes
        val beach = GameCatalog.zones[ZoneId.BEACH]!!
        assertTrue(beach.tiles.any { row -> row.any { it == TileType.WOODEN_DOCK } })
        assertTrue(beach.tiles.any { row -> row.any { it == TileType.SHORELINE_WATER } })
        assertTrue(beach.monsterSpawns.any { it.first == "water_slime" })

        // Verify every zone portal lands on a walkable tile in the destination zone
        for ((zoneId, map) in GameCatalog.zones) {
            for (portal in map.portals) {
                val dest = GameCatalog.zones[portal.targetZone]!!
                val tile = dest.tiles[portal.targetTileY][portal.targetTileX]
                assertFalse(
                    "Portal from $zoneId to ${portal.targetZone} lands on solid tile $tile at (${portal.targetTileX}, ${portal.targetTileY})",
                    GameCatalog.isSolidTile(tile)
                )
            }
        }
    }

    @Test
    fun fase3_monsterAnimationStatesAndProportions() {
        assertEquals(4, EnemyAnimState.entries.size)
        assertEquals(4, EnemyAnimState.IDLE.frameCount)
        assertEquals(4, EnemyAnimState.WALK.frameCount)
        assertEquals(4, EnemyAnimState.ATTACK.frameCount)
        assertEquals(2, EnemyAnimState.HIT.frameCount)

        val slime = GameCatalog.monsterMap["slime"]!!
        val goblin = GameCatalog.monsterMap["goblin"]!!
        val orc = GameCatalog.monsterMap["orc_warrior"]!!
        val golem = GameCatalog.monsterMap["iron_golem"]!!
        val wyrm = GameCatalog.monsterMap["ancient_wyrm"]!!
        val laplace = GameCatalog.monsterMap["laplace_fragment"]!!

        assertTrue(slime.heightPx < goblin.heightPx)
        assertTrue(goblin.heightPx < orc.heightPx)
        assertTrue(orc.heightPx < golem.heightPx)
        assertTrue(golem.heightPx < wyrm.heightPx)
        assertTrue(wyrm.heightPx < laplace.heightPx)
    }

    @Test
    fun fase4_particleEmitterDistinctionAndQualityBudget() {
        val fireSkill = ParticleEmitter.emitAttackParticles(ElementType.FIRE, 100f, 100f, Direction.RIGHT, isSkill = true, EffectQuality.HIGH)
        val fireBasic = ParticleEmitter.emitAttackParticles(ElementType.FIRE, 100f, 100f, Direction.RIGHT, isSkill = false, EffectQuality.HIGH)
        assertTrue(fireSkill.size > fireBasic.size)
        assertTrue(fireSkill.any { it.shape == ParticleShape.SMOKE })
        assertTrue(fireSkill.any { it.shape == ParticleShape.STREAK })

        val waterSkill = ParticleEmitter.emitAttackParticles(ElementType.WATER, 100f, 100f, Direction.DOWN, isSkill = true, EffectQuality.HIGH)
        assertTrue(waterSkill.all { it.gravity > 100f })

        val windSkill = ParticleEmitter.emitAttackParticles(ElementType.WIND, 100f, 100f, Direction.LEFT, isSkill = true, EffectQuality.HIGH)
        assertTrue(windSkill.all { it.shape == ParticleShape.STREAK && it.spinRate > 0f })

        val earthSkill = ParticleEmitter.emitAttackParticles(ElementType.EARTH, 100f, 100f, Direction.UP, isSkill = true, EffectQuality.HIGH)
        assertTrue(earthSkill.any { it.shape == ParticleShape.SMOKE })
        assertTrue(earthSkill.any { it.gravity > 150f && it.outlineColor != null })

        val lightningSkill = ParticleEmitter.emitAttackParticles(ElementType.LIGHTNING, 100f, 100f, Direction.DOWN, isSkill = true, EffectQuality.HIGH)
        assertTrue(lightningSkill.any { it.shape == ParticleShape.LIGHTNING_BRANCH })
        assertTrue(lightningSkill.any { it.shape == ParticleShape.SPARK_CROSS })

        val lowFire = ParticleEmitter.emitAttackParticles(ElementType.FIRE, 100f, 100f, Direction.DOWN, isSkill = true, EffectQuality.LOW)
        val medFire = ParticleEmitter.emitAttackParticles(ElementType.FIRE, 100f, 100f, Direction.DOWN, isSkill = true, EffectQuality.MEDIUM)
        assertTrue(lowFire.size < medFire.size)
        assertTrue(medFire.size < fireSkill.size)
        assertTrue(
            ParticleEmitter.maxActiveParticles(EffectQuality.LOW) <
                ParticleEmitter.maxActiveParticles(EffectQuality.MEDIUM)
        )
    }

    @Test
    fun fase5_rpgHudFramesAndSkillTiers() {
        assertEquals(4, HudFrameStyle.entries.size)
        assertEquals(6, SkillTier.entries.size)
        for (tier in SkillTier.entries) {
            assertTrue("SkillTier $tier should have skills in catalog", GameCatalog.skills.any { it.tier == tier })
        }
    }

    @Test
    fun fase6_dayNightCycleContinuityAndNpcSchedules() {
        assertEquals(3600f, WorldTimeConfig.PHASE_DURATION_SECONDS, 0.001f)
        assertEquals(5, TimePhase.entries.size)
        assertEquals(18000f, WorldTimeConfig.FULL_CYCLE_SECONDS, 0.001f)

        // Verify phase order: Pagi -> Siang -> Sore -> Malam -> Tengah Malam -> Pagi
        assertEquals(TimePhase.PAGI, WorldTimeHelper.currentPhase(0f))
        assertEquals(TimePhase.SIANG, WorldTimeHelper.currentPhase(3600f))
        assertEquals(TimePhase.SORE, WorldTimeHelper.currentPhase(7200f))
        assertEquals(TimePhase.MALAM, WorldTimeHelper.currentPhase(10800f))
        assertEquals(TimePhase.TENGAH_MALAM, WorldTimeHelper.currentPhase(14400f))
        assertEquals(TimePhase.PAGI, WorldTimeHelper.currentPhase(18000f))

        // Verify elapsed time recalculation across app restart
        val resumedAtNight = WorldTimeHelper.advanceTime(900f, 3600f * 3f)
        assertEquals(TimePhase.MALAM, WorldTimeHelper.currentPhase(resumedAtNight))
        val wrappedToDay = WorldTimeHelper.advanceTime(14400f, 3600f * 2f)
        assertEquals(TimePhase.SIANG, WorldTimeHelper.currentPhase(wrappedToDay))

        // Verify smooth color transition without jumps across full 5-hour cycle
        val step = 15f
        var prev = WorldTimeHelper.computeLightingOverlay(0f, isIndoor = false)
        var t = step
        while (t <= WorldTimeConfig.FULL_CYCLE_SECONDS) {
            val cur = WorldTimeHelper.computeLightingOverlay(t, isIndoor = false)
            assertTrue("Red delta too high at $t", kotlin.math.abs(cur.red - prev.red) < 0.02f)
            assertTrue("Green delta too high at $t", kotlin.math.abs(cur.green - prev.green) < 0.02f)
            assertTrue("Blue delta too high at $t", kotlin.math.abs(cur.blue - prev.blue) < 0.02f)
            assertTrue("Alpha delta too high at $t", kotlin.math.abs(cur.alpha - prev.alpha) < 0.02f)
            prev = cur
            t += step
        }

        // Verify Midnight is darker than Day
        val dayAlpha = WorldTimeHelper.computeLightingOverlay(5400f, isIndoor = false).alpha
        val midnightAlpha = WorldTimeHelper.computeLightingOverlay(16200f, isIndoor = false).alpha
        assertTrue(midnightAlpha > dayAlpha)

        // Verify NPC schedules: outdoor merchants open in Pagi/Siang/Sore, closed at Malam/Tengah Malam
        val jonas = GameCatalog.npcs.first { it.id == "merchant_ars_out" }
        assertTrue(jonas.isAvailableAt(TimePhase.PAGI))
        assertTrue(jonas.isAvailableAt(TimePhase.SIANG))
        assertTrue(jonas.isAvailableAt(TimePhase.SORE))
        assertFalse(jonas.isAvailableAt(TimePhase.MALAM))
        assertFalse(jonas.isAvailableAt(TimePhase.TENGAH_MALAM))
    }

    @Test
    fun fase7_derenTravelNpcRacesAndNewRoles() {
        // 1. All 4 NPC races exist in the world
        assertEquals(4, NpcRace.entries.size)
        for (race in NpcRace.entries) {
            assertTrue("NpcRace $race should exist in GameCatalog.npcs", GameCatalog.npcs.any { it.race == race })
        }

        // 2. Deren exists at Sharia and Ars and offers 5-10s walkable routes
        val derenSharia = GameCatalog.npcs.firstOrNull { it.id == "deren_sharia" && it.zoneId == ZoneId.SHARIA }
        val derenArs = GameCatalog.npcs.firstOrNull { it.id == "deren_ars" && it.zoneId == ZoneId.ARS }
        assertNotNull(derenSharia)
        assertNotNull(derenArs)
        for (origin in listOf(ZoneId.SHARIA, ZoneId.ARS)) {
            val dests = GameCatalog.getDerenDestinations(origin)
            assertTrue("Deren from $origin should offer destinations", dests.isNotEmpty())
            for (d in dests) {
                assertTrue("Duration ${d.durationSec} must be within 5..10s", d.durationSec in 5.0f..10.0f)
                val map = GameCatalog.zones[d.zoneId]!!
                val tile = map.tiles[d.spawnTileY][d.spawnTileX]
                assertFalse("Deren spawn tile must be walkable in ${d.zoneId}", GameCatalog.isSolidTile(tile))
            }
        }

        // 3. All 7 HeroPath roles and 4 new starter skills exist cleanly
        assertEquals(7, HeroPath.entries.size)
        val expectedNewIds = setOf("assassin", "archer", "bandit", "royal_guard")
        assertTrue(HeroPath.entries.map { it.id }.containsAll(expectedNewIds))
        val draftSkillIds = listOf("as_shadow_step", "ar_pierce_shot", "bd_pilfer_strike", "rg_aegis_bastion")
        for (sid in draftSkillIds) {
            assertNotNull("Role starter skill $sid must exist in skillMap", GameCatalog.skillMap[sid])
        }

        // 4. Former teleport_scroll item is repurposed to a healing ration without teleport lore
        val ration = GameCatalog.getItem("teleport_scroll")!!
        assertTrue(ration.healHp > 0)
        assertFalse(ration.nameEn.contains("Teleport", ignoreCase = true))
    }

    @Test
    fun fase8_characterCreationCustomizationAndMigration() {
        // 1. Gender & Creation Mode choices
        assertEquals(2, CharacterGender.entries.size)
        assertEquals(2, CreationMode.entries.size)

        // 2. Minimum 6 skin tones & multiple hair styles/colors, outfits, accessories
        assertTrue(SkinTone.entries.size >= 6)
        assertTrue(HairStyle.entries.size >= 5)
        assertTrue(HairColor.entries.size >= 7)
        assertTrue(OutfitStyle.entries.size >= 6)
        assertTrue(HeroAccessory.entries.size >= 6)

        // 3. Pre-Made presets
        assertTrue(GameCatalog.premadePresets.size >= 4)
        assertTrue(GameCatalog.premadePresets.any { it.appearance.gender == CharacterGender.MALE })
        assertTrue(GameCatalog.premadePresets.any { it.appearance.gender == CharacterGender.FEMALE })

        // 4. Distinct cache keys for distinct customization
        val a1 = CharacterAppearance(
            gender = CharacterGender.MALE,
            hairStyle = HairStyle.SHORT,
            outfitStyle = OutfitStyle.DEFAULT,
            accessory = HeroAccessory.NONE
        )
        val a2 = CharacterAppearance(
            gender = CharacterGender.FEMALE,
            hairStyle = HairStyle.BRAIDED,
            outfitStyle = OutfitStyle.ROYAL_GOLD,
            accessory = HeroAccessory.CAPE
        )
        assertNotEquals(a1.cacheKey(), a2.cacheKey())

        // 5. Room SaveSlotEntity defaults preserve backward compatibility and MIGRATION_3_4 exists
        val legacySave = SaveSlotEntity(
            heroName = "Legacy",
            pathId = "sword",
            skinId = 1,
            hairId = "brown",
            level = 5,
            xp = 10,
            skillPoints = 1,
            gold = 200,
            hp = 120,
            mp = 40,
            sta = 100,
            zoneId = "ars",
            posX = 368f,
            posY = 320f,
            inventoryJson = "[]",
            equipmentJson = "{}",
            unlockedSkillsJson = "[]",
            equippedSkillsJson = "[]",
            questsJson = "[]",
            openedChestsJson = "[]"
        )
        assertEquals("male", legacySave.genderId)
        assertEquals("short", legacySave.hairStyleId)
        assertEquals("default", legacySave.outfitStyleId)
        assertEquals("none", legacySave.accessoryId)
        assertEquals(3, IronFightDatabase.MIGRATION_3_4.startVersion)
        assertEquals(4, IronFightDatabase.MIGRATION_3_4.endVersion)
    }

    @Test
    fun fase9_shopEconomyBuySellAndQuestGuard() {
        // 1. Every city has at least one active merchant with valid catalog items and positive stock
        val cities = listOf(
            ZoneId.ARS, ZoneId.SHARIA, ZoneId.RATAKIA,
            ZoneId.RAPAN, ZoneId.RIKARISU, ZoneId.ROA
        )
        for (city in cities) {
            val merchants = GameCatalog.npcs.filter { it.zoneId == city && it.shopItemIds.isNotEmpty() }
            assertTrue("City $city must have at least one shop NPC", merchants.isNotEmpty())
            merchants.forEach { npc ->
                npc.shopItemIds.forEach { itemId ->
                    val item = GameCatalog.getItem(itemId)
                    assertNotNull("Merchant ${npc.id} item $itemId must exist", item)
                    assertTrue("Shop item $itemId must have positive price", item!!.price > 0)
                    assertTrue("Shop item $itemId must have positive stock", EconomyHelper.defaultStockForItem(item) > 0)
                }
            }
        }

        // 2. Buy with quantity deducts exact gold & reduces stock
        val hpPotion = GameCatalog.getItem("health_potion")!! // 25 G
        val startStock = EconomyHelper.defaultStockForItem(hpPotion)
        val buyOk = EconomyHelper.executeBuy(
            currentGold = 100,
            inventory = emptyList(),
            item = hpPotion,
            quantity = 3,
            availableStock = startStock
        )
        assertTrue(buyOk.success)
        assertEquals(25, buyOk.gold)
        assertEquals(startStock - 3, buyOk.remainingStock)
        assertEquals(3, buyOk.inventory.first { it.itemId == "health_potion" }.quantity)

        // 3. Buying beyond gold or stock cannot produce negative gold
        val buyTooCostly = EconomyHelper.executeBuy(
            currentGold = 40,
            inventory = emptyList(),
            item = hpPotion,
            quantity = 2, // 50 G > 40 G
            availableStock = startStock
        )
        assertFalse(buyTooCostly.success)
        assertEquals(40, buyTooCostly.gold)
        assertTrue(buyTooCostly.gold >= 0)

        val buyOutOfStock = EconomyHelper.executeBuy(
            currentGold = 1000,
            inventory = emptyList(),
            item = hpPotion,
            quantity = startStock + 1,
            availableStock = startStock
        )
        assertFalse(buyOutOfStock.success)
        assertEquals(1000, buyOutOfStock.gold)

        // 4. Sell price is strictly 50% of buy price
        val ironSword = GameCatalog.getItem("iron_sword")!! // 110 G -> 55 G sell
        assertEquals(55, EconomyHelper.sellUnitPrice(ironSword))
        val sellOk = EconomyHelper.executeSell(
            currentGold = 25,
            inventory = listOf(InventoryEntry("iron_sword", 2)),
            item = ironSword,
            quantity = 2
        )
        assertTrue(sellOk.success)
        assertEquals(25 + 110, sellOk.gold)
        assertTrue(sellOk.inventory.isEmpty())

        // 5. Quest items cannot be sold
        val questLetter = GameCatalog.getItem("quest_letter")!!
        assertEquals(ItemCategory.QUEST, questLetter.category)
        assertFalse(EconomyHelper.canSell(questLetter))
        assertEquals(0, EconomyHelper.sellUnitPrice(questLetter))
        val sellQuestBlocked = EconomyHelper.executeSell(
            currentGold = 50,
            inventory = listOf(InventoryEntry("quest_letter", 1)),
            item = questLetter,
            quantity = 1
        )
        assertFalse(sellQuestBlocked.success)
        assertEquals(50, sellQuestBlocked.gold)
        assertEquals(1, sellQuestBlocked.inventory.size)
    }

    @Test
    fun fase10_branchingDialogueQuestsAndCutscenes() {
        // 1. Every chapter (1..4) has a cutscene and both Main & Side quests
        for (ch in 1..StoryQuestHelper.MAX_CHAPTER) {
            val cutscene = StoryCatalog.chapterCutscenes[ch]
            assertNotNull("Chapter $ch must have a cutscene", cutscene)
            assertTrue("Chapter $ch cutscene must have >= 2 slides", cutscene!!.slides.size >= 2)

            val chapterQuests = GameCatalog.quests.filter { it.chapter == ch }
            assertTrue("Chapter $ch must have at least one Main Quest", chapterQuests.any { it.isMainQuest })
            assertTrue("Chapter $ch must have at least one Side Quest", chapterQuests.any { !it.isMainQuest })
            chapterQuests.forEach { q ->
                assertNotNull("Quest ${q.id} monster ${q.targetMonsterId} must exist", GameCatalog.monsterMap[q.targetMonsterId])
                if (q.rewardItemId != null) {
                    assertNotNull("Quest ${q.id} reward ${q.rewardItemId} must exist", GameCatalog.getItem(q.rewardItemId))
                }
            }
        }

        // 2. Every branching dialogue tree resolves to valid nodes and valid next/quest/item IDs
        assertTrue(StoryCatalog.dialogueTrees.size >= 5)
        StoryCatalog.dialogueTrees.forEach { (npcId, tree) ->
            assertNotNull("Dialogue tree NPC $npcId must exist in GameCatalog", GameCatalog.npcs.firstOrNull { it.id == npcId })
            val startNodeId = tree.entryResolver(emptyMap(), emptyMap())
            assertTrue("NPC $npcId startNode $startNodeId must exist", startNodeId in tree.nodes)
            tree.nodes.values.forEach { node ->
                node.choices.forEach { c ->
                    if (c.nextNodeId != null) {
                        assertTrue("Choice ${c.id} target ${c.nextNodeId} must exist", c.nextNodeId in tree.nodes)
                    }
                    if (c.acceptQuestId != null) {
                        assertNotNull("Choice ${c.id} quest ${c.acceptQuestId} must exist", GameCatalog.questMap[c.acceptQuestId])
                    }
                    if (c.grantItemId != null) {
                        assertNotNull("Choice ${c.id} item ${c.grantItemId} must exist", GameCatalog.getItem(c.grantItemId))
                    }
                }
            }
        }

        // 3. Saved branching dialogue choices measurably alter downstream quest rewards
        val arsMain = GameCatalog.questMap["q_ars_slimes"]!!
        val heroicReward = StoryQuestHelper.effectiveQuestRewards(arsMain, mapOf("ars_stance" to "heroic"))
        val mercReward = StoryQuestHelper.effectiveQuestRewards(arsMain, mapOf("ars_stance" to "mercenary"))
        assertTrue(mercReward.gold > heroicReward.gold)
        assertTrue(heroicReward.xp > mercReward.xp)
        assertNotNull(heroicReward.bonusItemId)

        val ratakiaMain = GameCatalog.questMap["q_ratakia_boss"]!!
        val baseRatakia = StoryQuestHelper.effectiveQuestRewards(ratakiaMain, emptyMap())
        val alliedScoutRatakia = StoryQuestHelper.effectiveQuestRewards(
            ratakiaMain,
            mapOf("korin_trust" to "allied", "sharia_strategy" to "stealth")
        )
        assertTrue(alliedScoutRatakia.gold > baseRatakia.gold)
        assertEquals("elixir", alliedScoutRatakia.bonusItemId)

        // 4. Cutscene chapter trigger & skip tracking
        assertEquals(1, StoryQuestHelper.pendingCutsceneChapter(ZoneId.ARS, emptySet()))
        assertEquals(null, StoryQuestHelper.pendingCutsceneChapter(ZoneId.ARS, setOf(1)))
        assertEquals(2, StoryQuestHelper.pendingCutsceneChapter(ZoneId.SHARIA, setOf(1)))
        assertEquals(3, StoryQuestHelper.pendingCutsceneChapter(ZoneId.RATAKIA, setOf(1, 2)))
        assertEquals(4, StoryQuestHelper.pendingCutsceneChapter(ZoneId.ROA, setOf(1, 2, 3)))

        // 5. Room schema v5 migration & legacy SaveSlotEntity backward compatibility
        val legacySave = SaveSlotEntity(
            heroName = "Legacy",
            pathId = "sword",
            skinId = 1,
            hairId = "brown",
            level = 5,
            xp = 10,
            skillPoints = 1,
            gold = 200,
            hp = 120,
            mp = 40,
            sta = 100,
            zoneId = "ars",
            posX = 368f,
            posY = 320f,
            inventoryJson = "[]",
            equipmentJson = "{}",
            unlockedSkillsJson = "[]",
            equippedSkillsJson = "[]",
            questsJson = "[]",
            openedChestsJson = "[]"
        )
        assertEquals("{}", legacySave.storyFlagsJson)
        assertEquals("[]", legacySave.viewedChaptersJson)
        assertEquals(4, IronFightDatabase.MIGRATION_4_5.startVersion)
        assertEquals(5, IronFightDatabase.MIGRATION_4_5.endVersion)
    }

    @Test
    fun fase11_easterEggAndEndlessDungeon() {
        // 1. Pendekar Tengkorak Easter Egg NPC in Whispering Forest beside Cave Ruins landmark
        val forest = GameCatalog.zones[ZoneId.FOREST]!!
        val skullNpc = GameCatalog.npcs.firstOrNull { it.id == "pendekar_tengkorak" }
        assertNotNull("Pendekar Tengkorak NPC must exist", skullNpc)
        assertEquals(ZoneId.FOREST, skullNpc!!.zoneId)
        assertFalse(
            "Pendekar Tengkorak must stand on a walkable tile in Forest",
            GameCatalog.isSolidTile(forest.tiles[skullNpc.tileY][skullNpc.tileX])
        )
        assertTrue("Forest must contain cave ruins DUNGEON_WALL tiles", forest.tiles.any { r -> r.any { it == TileType.DUNGEON_WALL } })
        assertTrue("Forest must contain cave ruins TORCH tiles", forest.tiles.any { r -> r.any { it == TileType.TORCH } })
        assertTrue(
            "Forest must link via portal to ENDLESS_DUNGEON",
            forest.portals.any { it.targetZone == ZoneId.ENDLESS_DUNGEON }
        )

        // 2. Pendekar Tengkorak branching dialogue supports Floor 1, Resume, and Ruins Lore
        val skullTree = StoryCatalog.dialogueTrees["pendekar_tengkorak"]
        assertNotNull(skullTree)
        val introChoices = skullTree!!.nodes["intro"]!!.choices
        assertTrue(introChoices.any { it.dungeonAction == EndlessDungeonHelper.ACTION_ENTER_FLOOR_1 })
        assertTrue(introChoices.any { it.dungeonAction == EndlessDungeonHelper.ACTION_RESUME_FLOOR })
        assertTrue(introChoices.any { it.nextNodeId == "lore" })

        // 3. Endless Dungeon map layout & walkable spawn points
        val dungeon = GameCatalog.zones[ZoneId.ENDLESS_DUNGEON]!!
        assertTrue(dungeon.tiles.any { r -> r.any { it == TileType.STAIRS } })
        assertTrue(dungeon.portals.any { it.targetZone == ZoneId.FOREST })
        assertEquals(null, StoryQuestHelper.pendingCutsceneChapter(ZoneId.ENDLESS_DUNGEON, emptySet()))
        for ((tx, ty) in EndlessDungeonHelper.floorSpawnCoords) {
            assertFalse(
                "Endless Dungeon spawn ($tx,$ty) must be walkable",
                GameCatalog.isSolidTile(dungeon.tiles[ty][tx])
            )
        }

        // 4. Unbounded floor scaling for HP, ATK, rewards, and loot drop chance
        val goblin = GameCatalog.monsterMap["goblin"]!!
        val f1 = EndlessDungeonHelper.scaleMonsterForFloor(goblin, 1)
        val f5 = EndlessDungeonHelper.scaleMonsterForFloor(goblin, 5)
        val f25 = EndlessDungeonHelper.scaleMonsterForFloor(goblin, 25)
        val f100 = EndlessDungeonHelper.scaleMonsterForFloor(goblin, 100)

        assertTrue(f5.maxHp > f1.maxHp && f25.maxHp > f5.maxHp && f100.maxHp > f25.maxHp)
        assertTrue(f5.atk > f1.atk && f25.atk > f5.atk && f100.atk > f25.atk)
        assertTrue(f25.goldReward > f5.goldReward && f100.goldReward > f25.goldReward)

        val chance1 = EndlessDungeonHelper.rareLootChanceForFloor(1)
        val chance5 = EndlessDungeonHelper.rareLootChanceForFloor(5)
        val chance15 = EndlessDungeonHelper.rareLootChanceForFloor(15)
        val chance50 = EndlessDungeonHelper.rareLootChanceForFloor(50)
        assertTrue(chance5 > chance1 && chance15 > chance5 && chance50 > chance15)
        assertTrue(EndlessDungeonHelper.rareLootPoolForFloor(25).all { GameCatalog.getItem(it) != null })
        assertNotNull(EndlessDungeonHelper.rollBonusRareDrop(25, 0.01f, 0.9f))

        // Bosses appear on every 5th floor & all monster IDs exist
        for (floor in listOf(1, 5, 10, 15, 42)) {
            val roster = EndlessDungeonHelper.pickFloorMonsterIds(floor)
            assertTrue(roster.isNotEmpty())
            assertTrue(roster.all { GameCatalog.monsterMap[it] != null })
            if (floor % 5 == 0) {
                assertTrue(roster.any { GameCatalog.monsterMap[it]!!.isBoss })
            }
        }

        // 5. Room schema v6 persistence defaults for Endless Dungeon progress
        val save = SaveSlotEntity(
            heroName = "DungeonRunner", pathId = "sword", skinId = 1, hairId = "brown",
            level = 10, xp = 0, skillPoints = 0, gold = 500, hp = 200, mp = 60, sta = 100,
            zoneId = "biome_forest", posX = 944f, posY = 208f,
            inventoryJson = "[]", equipmentJson = "{}", unlockedSkillsJson = "[]",
            equippedSkillsJson = "[]", questsJson = "[]", openedChestsJson = "[]"
        )
        assertEquals(1, save.currentDungeonFloor)
        assertEquals(0, save.highestDungeonFloor)
        assertEquals(ZoneId.FOREST.id, save.dungeonReturnZone)
        assertEquals(5, IronFightDatabase.MIGRATION_5_6.startVersion)
        assertEquals(6, IronFightDatabase.MIGRATION_5_6.endVersion)
    }

    @Test
    fun fase12_creditsAboutAndCommunityConfig() {
        assertEquals("1.1.0", CommunityConfig.APP_VERSION)
        assertEquals("https://whatsapp.com/channel/0029Vb8XLU0ICVfk3AwgJw0C", CommunityConfig.communityChannelUrl())
        assertEquals("62882018048974", CommunityConfig.NOMOR_WA_DONASI)
        assertEquals("62882018048974", CommunityConfig.normalizedWhatsAppDigits())
        assertEquals("628123456789", CommunityConfig.normalizedWhatsAppDigits("0812-3456-789"))
        assertEquals("whatsapp://send?phone=62882018048974", CommunityConfig.whatsAppAppUri())
        assertEquals("https://wa.me/62882018048974", CommunityConfig.whatsAppWebUrl())
    }

    @Test
    fun fase13_combatStatsAndBuffRegression() {
        val base = GameUiState(level = 1, path = HeroPath.SWORD)
        val baseStats = base.computeStats()
        assertTrue(baseStats.maxHp >= 120)
        assertTrue(baseStats.atk >= 20)

        // Active status buff grants +30% ATK/MAG and +20% DEF as in v1.0.11
        val buffed = base.copy(buffTimer = 5.0f).computeStats()
        assertEquals((baseStats.atk * 1.3f).toInt(), buffed.atk)
        assertEquals((baseStats.mag * 1.3f).toInt(), buffed.mag)
        assertEquals((baseStats.def * 1.2f).toInt(), buffed.def)

        // Passive skill ascension & vitality stack cleanly
        val ascended = base.copy(unlockedSkills = setOf("sw_slash", "ps_vitality", "ps_ascension")).computeStats()
        assertEquals(baseStats.maxHp + 150, ascended.maxHp)
        assertEquals(baseStats.atk + 25, ascended.atk)
        assertEquals(baseStats.mag + 25, ascended.mag)
    }
}


