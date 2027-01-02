package com.ironfight.server.world

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

/** Portal dari zona asal: kalau pemain berada di (portalX, portalY), pindah ke toZoneId (targetX, targetY). */
@Serializable
data class PortalDef(
    val toZoneId: String,
    val portalX: Int,
    val portalY: Int,
    val targetX: Int,
    val targetY: Int,
    val name: String = ""
)

/** Spawn mob dari spawns[] di JSON zona. */
@Serializable
data class SpawnDef(
    val specId: String,
    val count: Int,
    val tier: Int = 1
)

/** Layout zona untuk server: tiles (baris string), portals, spawns. Field lain diabaikan. */
@Serializable
data class ZoneLayout(
    val id: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val tiles: List<String> = emptyList(),
    val portals: List<PortalDef> = emptyList(),
    val spawns: List<SpawnDef> = emptyList()
)

/**
 * Zona dibaca dari resources/world/<id>.json (dicopy dari assets/world).
 * Daftar file ditulis eksplisit karena listing isi resource tidak andal di dalam fat JAR.
 * Dimuat sekali saat pertama dipakai (lazy, thread-safe).
 */
object ZoneStore {

    private val log = LoggerFactory.getLogger("com.ironfight.server.world.ZoneStore")

    private val zoneFiles = listOf(
        "ars_village",
        "rimba_forest",
        "gua_serigala",
        "padang_batu",
        "kota_sharia"
    )

    private val json = Json { ignoreUnknownKeys = true }

    /** Teks mentah tiap zona, dibaca sekali. */
    private val texts: Map<String, String> by lazy { readAll() }

    private val zones: Map<String, ZoneModel> by lazy { loadZones() }

    private val layouts: Map<String, ZoneLayout> by lazy { loadLayouts() }

    fun get(id: String): ZoneModel? = zones[id]

    /** Layout (tiles, portals, spawns) untuk server. Null jika zona tidak dikenal. */
    fun layout(id: String): ZoneLayout? = layouts[id]

    fun allIds(): List<String> = zones.keys.toList()

    private fun readAll(): Map<String, String> {
        val result = LinkedHashMap<String, String>()
        for (name in zoneFiles) {
            val path = "world/$name.json"
            val stream = ZoneStore::class.java.classLoader.getResourceAsStream(path)
                ?: throw IllegalStateException("Resource $path tidak ditemukan di classpath")
            result[name] = stream.use { String(it.readBytes(), Charsets.UTF_8) }
        }
        return result
    }

    private fun loadZones(): Map<String, ZoneModel> {
        val result = LinkedHashMap<String, ZoneModel>()
        for ((name, text) in texts) {
            val zone = json.decodeFromString(ZoneModel.serializer(), text)
            require(zone.id == name) { "id di world/$name.json (${zone.id}) tidak sama dengan nama file" }
            result[zone.id] = zone
        }
        log.info("Zona dimuat: ${result.keys}")
        return result
    }

    private fun loadLayouts(): Map<String, ZoneLayout> {
        val result = LinkedHashMap<String, ZoneLayout>()
        for ((name, text) in texts) {
            val layout = json.decodeFromString(ZoneLayout.serializer(), text)
            require(layout.tiles.size == layout.height) { "tiles di $name: jumlah baris tidak sama dengan height" }
            require(layout.tiles.all { it.length == layout.width }) { "tiles di $name: panjang baris tidak sama dengan width" }
            result[name] = layout
        }
        return result
    }
}
