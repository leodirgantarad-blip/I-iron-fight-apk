package com.example.multiplayer.world

import android.content.Context
import android.util.Log
import java.util.concurrent.ConcurrentHashMap

/** Registry zona world. Memuat semua JSON di assets/world sekali; JSON rusak dilewati dan dicatat. */
object WorldZoneRegistry {
    private const val TAG = "WorldZoneRegistry"
    private const val ASSET_DIR = "world"

    private val zones = ConcurrentHashMap<String, WorldZoneDef>()
    private val lock = Any()

    @Volatile
    private var loaded = false

    fun loadAll(context: Context) {
        if (loaded) return
        synchronized(lock) {
            if (loaded) return
            val names = try {
                context.assets.list(ASSET_DIR)?.toList().orEmpty()
            } catch (e: Exception) {
                Log.e(TAG, "Gagal membaca daftar assets/$ASSET_DIR", e)
                emptyList()
            }
            for (name in names) {
                if (!name.endsWith(".json")) continue
                try {
                    val text = context.assets.open("$ASSET_DIR/$name").bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val zone = parseWorldZone(text)
                    if (zone == null) {
                        Log.w(TAG, "Zona dilewati (JSON tidak valid): $name")
                    } else {
                        zones[zone.id] = zone
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Zona dilewati (gagal dibaca): $name", e)
                }
            }
            loaded = true
        }
    }

    fun get(id: String): WorldZoneDef? = zones[id]

    fun allIds(): List<String> = zones.keys.sorted()
}
