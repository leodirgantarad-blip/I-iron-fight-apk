package com.ironfight.server.world

import kotlinx.serialization.Serializable

/**
 * Subset field zona yang dipakai M3. Field lain di JSON (tiles, portals, spawns, ...)
 * diabaikan karena parser memakai ignoreUnknownKeys = true.
 */
@Serializable
data class ZoneModel(
    val id: String,
    val name: String,
    val type: String,
    val biome: String,
    val width: Int,
    val height: Int,
    val pvp: Boolean,
    val safe: Boolean,
    val defaultSpawnX: Int,
    val defaultSpawnY: Int
)
