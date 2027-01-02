package com.ironfight.server.world

/**
 * Statistik mob per specId. specId harus cocok dengan spawns[].specId di resources/world/....json.
 * speed dalam tile/detik.
 */
object MobCatalog {

    data class Stat(val hp: Int, val atk: Int, val speed: Double, val xp: Int, val gold: Int)

    private val stats: Map<String, Stat> = mapOf(
        "forest_wolf" to Stat(hp = 50, atk = 5, speed = 2.0, xp = 15, gold = 8),
        "goblin" to Stat(hp = 40, atk = 4, speed = 1.8, xp = 10, gold = 5)
    )

    fun stat(specId: String): Stat? = stats[specId]
}
