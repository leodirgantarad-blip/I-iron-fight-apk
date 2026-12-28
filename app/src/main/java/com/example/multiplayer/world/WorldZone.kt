package com.example.multiplayer.world

import com.example.model.TileType

/** Definisi satu zona world (tilemap + metadata). tiles[y][x]. */
data class WorldZoneDef(
    val id: String,
    val name: String,
    val type: String,
    val biome: String,
    val width: Int,
    val height: Int,
    val pvp: Boolean,
    val safe: Boolean,
    val tiles: Array<Array<TileType>>,
    val portals: List<WorldPortalDef>,
    val spawns: List<WorldSpawnDef>,
    val defaultSpawnX: Int,
    val defaultSpawnY: Int
)

/** Portal di (portalX, portalY) yang membawa pemain ke zona [toZoneId] di (targetX, targetY). */
data class WorldPortalDef(
    val toZoneId: String,
    val portalX: Int,
    val portalY: Int,
    val targetX: Int,
    val targetY: Int,
    val name: String
)

/** Spawn monster per zona. specId harus cocok dengan MonsterSpec.id di GameCatalog. */
data class WorldSpawnDef(
    val specId: String,
    val count: Int,
    val tier: Int
)
