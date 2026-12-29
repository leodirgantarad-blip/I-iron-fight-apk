package com.example.multiplayer.ui

import com.example.model.Direction
import com.example.model.EnemyAnimState
import com.example.model.GameCatalog
import com.example.model.MonsterSpec
import com.example.model.TileType
import com.example.multiplayer.world.WorldZoneDef
import kotlin.math.abs
import kotlin.random.Random

/**
 * Mob ambient untuk World Preview. Hanya idle bob, tanpa movement dan combat.
 * Posisi dalam tile (5.5 = tengah tile 5).
 */
internal data class PreviewMob(
    val spec: MonsterSpec,
    val x: Float,
    val y: Float,
    val facing: Direction = Direction.DOWN,
    val animState: EnemyAnimState = EnemyAnimState.IDLE,
    val animTimer: Float = 0f
)

/** Batas total mob aktif per zona. */
internal const val PREVIEW_MOB_CAP = 30

/** Batas mob per baris spawn di WorldZoneDef.spawns. */
private const val PREVIEW_MOB_PER_SPAWN = 8

/** Radius (tile) di sekitar spawn pemain yang dikosongkan dari mob. */
private const val PREVIEW_SAFE_RADIUS = 3

private val NON_SPAWN_TILES = setOf(
    TileType.TREE, TileType.WATER, TileType.SHORELINE_WATER, TileType.ROCK, TileType.PORTAL,
    TileType.HOUSE_WALL, TileType.HOUSE_ROOF, TileType.HOUSE_DOOR, TileType.CITY_BRICK,
    TileType.DUNGEON_WALL, TileType.FENCE, TileType.MAGIC_PILLAR, TileType.TORCH,
    TileType.CHEST_CLOSED, TileType.STAIRS
)

/** Deterministik per zona (seed dari id). Mengembalikan paling banyak PREVIEW_MOB_CAP mob. */
internal fun spawnPreviewMobs(zone: WorldZoneDef, spawnX: Int, spawnY: Int, seed: Long): List<PreviewMob> {
    val rng = Random(seed)
    val free = ArrayList<Pair<Int, Int>>()
    for (ty in 0 until zone.height) {
        for (tx in 0 until zone.width) {
            val t = zone.tiles[ty][tx]
            if (t in NON_SPAWN_TILES || GameCatalog.isSolidTile(t)) continue
            if (abs(tx - spawnX) <= PREVIEW_SAFE_RADIUS && abs(ty - spawnY) <= PREVIEW_SAFE_RADIUS) continue
            free.add(tx to ty)
        }
    }
    val out = ArrayList<PreviewMob>()
    if (free.isEmpty()) return out
    spawnLoop@ for (sp in zone.spawns) {
        val spec = GameCatalog.monsterMap[sp.specId] ?: continue
        val n = minOf(sp.count, PREVIEW_MOB_PER_SPAWN)
        for (k in 0 until n) {
            if (out.size >= PREVIEW_MOB_CAP) break@spawnLoop
            val (tx, ty) = free[rng.nextInt(free.size)]
            out.add(
                PreviewMob(
                    spec = spec,
                    x = tx + 0.5f,
                    y = ty + 0.5f,
                    facing = Direction.entries[rng.nextInt(Direction.entries.size)]
                )
            )
        }
    }
    return out
}
