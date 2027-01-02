package com.ironfight.server.world

/**
 * State satu mob di server. Dikelola hanya di bawah lock [WorldHub].
 * state ∈ IDLE | WALK | HIT | DEAD. facing ∈ UP | DOWN | LEFT | RIGHT.
 * spawnX/spawnY: titik lahir (dipakai saat respawn). hitUntil/respawnAt: timer dalam ms epoch.
 */
data class MobSession(
    val id: String,
    val specId: String,
    val zoneId: String,
    var x: Double,
    var y: Double,
    var hp: Int,
    var maxHp: Int,
    var facing: String,
    var state: String,
    var lastUpdateAt: Long,
    var targetX: Double,
    var targetY: Double,
    val spawnX: Double,
    val spawnY: Double,
    var hitUntil: Long = 0L,
    var respawnAt: Long = 0L
)

fun MobSession.toView(): MobView =
    MobView(id = id, specId = specId, x = x, y = y, hp = hp, maxHp = maxHp, facing = facing, state = state)
