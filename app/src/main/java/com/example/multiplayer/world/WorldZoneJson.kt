package com.example.multiplayer.world

import com.example.model.TileType
import org.json.JSONArray
import org.json.JSONObject

/**
 * Mapping karakter ASCII -> TileType. 'V' adalah alias DUNGEON_WALL selain 'Y';
 * 'F' hanya FENCE (DUNGEON_FLOOR memakai 'X').
 */
private val TILE_CHARS: Map<Char, TileType> = mapOf(
    'G' to TileType.GRASS,
    'D' to TileType.DIRT_PATH,
    'W' to TileType.WATER,
    'S' to TileType.SHORELINE_WATER,
    'T' to TileType.TREE,
    'R' to TileType.ROCK,
    'H' to TileType.HOUSE_ROOF,
    'h' to TileType.HOUSE_WALL,
    'd' to TileType.HOUSE_DOOR,
    'F' to TileType.FENCE,
    'P' to TileType.PORTAL,
    'A' to TileType.GRAND_GATE,
    'M' to TileType.MARKET_STALL,
    'C' to TileType.CITY_BRICK,
    'I' to TileType.MAGIC_PILLAR,
    'X' to TileType.DUNGEON_FLOOR,
    'Y' to TileType.DUNGEON_WALL,
    'V' to TileType.DUNGEON_WALL,
    'L' to TileType.TORCH,
    'B' to TileType.CHEST_CLOSED,
    'Z' to TileType.STAIRS,
    'O' to TileType.OASIS,
    'U' to TileType.DUNE,
    'K' to TileType.CACTUS,
    'N' to TileType.DESERT_TENT
)

/**
 * Parse JSON zona. Mengembalikan null (tanpa melempar) jika format, ukuran,
 * karakter tile, atau portal tidak valid.
 */
fun parseWorldZone(json: String): WorldZoneDef? {
    return try {
        val o = JSONObject(json)
        val id = o.getString("id")
        val width = o.getInt("width")
        val height = o.getInt("height")
        if (id.isBlank() || width <= 0 || height <= 0) return null

        // Tiles: array baris, setiap baris panjangnya harus = width, jumlah baris = height.
        val rows = o.getJSONArray("tiles")
        if (rows.length() != height) return null
        val grid = ArrayList<Array<TileType>>(height)
        var portalTileCount = 0
        for (y in 0 until height) {
            val row = rows.getString(y)
            if (row.length != width) return null
            val line = Array(width) { TileType.GRASS }
            for (x in 0 until width) {
                val t = TILE_CHARS[row[x]] ?: return null
                if (t == TileType.PORTAL) portalTileCount++
                line[x] = t
            }
            grid.add(line)
        }

        // Portal: minimal satu 'P', dan setiap entry portals[] harus jatuh di tile PORTAL.
        val portalsJson = o.optJSONArray("portals") ?: JSONArray()
        val portals = ArrayList<WorldPortalDef>(portalsJson.length())
        for (i in 0 until portalsJson.length()) {
            val p = portalsJson.getJSONObject(i)
            val portal = WorldPortalDef(
                toZoneId = p.getString("toZoneId"),
                portalX = p.getInt("portalX"),
                portalY = p.getInt("portalY"),
                targetX = p.getInt("targetX"),
                targetY = p.getInt("targetY"),
                name = p.optString("name", "")
            )
            if (portal.portalX !in 0 until width || portal.portalY !in 0 until height) return null
            if (grid[portal.portalY][portal.portalX] != TileType.PORTAL) return null
            portals.add(portal)
        }
        if (portalTileCount < 1) return null

        // Spawn monster.
        val spawnsJson = o.optJSONArray("spawns") ?: JSONArray()
        val spawns = ArrayList<WorldSpawnDef>(spawnsJson.length())
        for (i in 0 until spawnsJson.length()) {
            val s = spawnsJson.getJSONObject(i)
            spawns.add(WorldSpawnDef(specId = s.getString("specId"), count = s.getInt("count"), tier = s.getInt("tier")))
        }

        val spawnX = o.getInt("defaultSpawnX")
        val spawnY = o.getInt("defaultSpawnY")
        if (spawnX !in 0 until width || spawnY !in 0 until height) return null

        WorldZoneDef(
            id = id,
            name = o.getString("name"),
            type = o.getString("type"),
            biome = o.getString("biome"),
            width = width,
            height = height,
            pvp = o.optBoolean("pvp", false),
            safe = o.optBoolean("safe", false),
            tiles = grid.toTypedArray(),
            portals = portals,
            spawns = spawns,
            defaultSpawnX = spawnX,
            defaultSpawnY = spawnY
        )
    } catch (e: Exception) {
        null
    }
}
