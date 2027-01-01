package com.ironfight.server.world

import kotlinx.serialization.json.Json
import org.slf4j.LoggerFactory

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

    private val zones: Map<String, ZoneModel> by lazy { loadAll() }

    fun get(id: String): ZoneModel? = zones[id]

    fun allIds(): List<String> = zones.keys.toList()

    private fun loadAll(): Map<String, ZoneModel> {
        val result = LinkedHashMap<String, ZoneModel>()
        for (name in zoneFiles) {
            val path = "world/$name.json"
            val stream = ZoneStore::class.java.classLoader.getResourceAsStream(path)
                ?: throw IllegalStateException("Resource $path tidak ditemukan di classpath")
            val text = stream.use { String(it.readBytes(), Charsets.UTF_8) }
            val zone = json.decodeFromString(ZoneModel.serializer(), text)
            require(zone.id == name) { "id di $path (${zone.id}) tidak sama dengan nama file" }
            result[zone.id] = zone
        }
        log.info("Zona dimuat: ${result.keys}")
        return result
    }
}
