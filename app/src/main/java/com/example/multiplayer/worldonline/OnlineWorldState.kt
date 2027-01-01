package com.example.multiplayer.worldonline

import com.example.model.Direction
import com.example.model.PlayerAnimState

/** Pemain lain. prevX/prevY = posisi target sebelumnya, dipakai untuk lerp ~100ms. */
data class OnlinePlayer(
    val id: String,
    val name: String,
    val level: Int,
    val x: Float,
    val y: Float,
    val facing: Direction,
    val anim: PlayerAnimState,
    val lastUpdateAt: Long,
    val prevX: Float = x,
    val prevY: Float = y
)

data class ChatEntry(
    val channel: String,
    val fromName: String,
    val fromLevel: Int,
    val text: String,
    val ts: Long,
    val isLocal: Boolean
)

data class OnlineWorldState(
    val connected: Boolean = false,
    val myId: String? = null,
    val zoneId: String? = null,
    val myX: Float = 0f,
    val myY: Float = 0f,
    val facing: Direction = Direction.DOWN,
    val anim: PlayerAnimState = PlayerAnimState.IDLE,
    val players: Map<String, OnlinePlayer> = emptyMap(),
    val chat: List<ChatEntry> = emptyList(),
    val errorMsg: String? = null,
    /** true jika token ditolak dan refresh gagal -> UI harus logout ke WELCOME. */
    val authFailed: Boolean = false
)

/** Wire string -> Direction. Nilai tidak dikenal jatuh ke DOWN. */
internal fun parseFacing(raw: String): Direction =
    runCatching { Direction.valueOf(raw) }.getOrDefault(Direction.DOWN)

/**
 * Wire string -> PlayerAnimState. Kontrak punya HIT, enum lokal tidak punya HIT, jadi HIT -> HURT.
 */
internal fun parseAnim(raw: String): PlayerAnimState = when (raw) {
    "WALK" -> PlayerAnimState.WALK
    "ATTACK" -> PlayerAnimState.ATTACK
    "HIT" -> PlayerAnimState.HURT
    else -> PlayerAnimState.IDLE
}

internal fun animToWire(anim: PlayerAnimState): String = when (anim) {
    PlayerAnimState.WALK -> "WALK"
    PlayerAnimState.ATTACK -> "ATTACK"
    PlayerAnimState.HURT -> "HIT"
    else -> "IDLE"
}
