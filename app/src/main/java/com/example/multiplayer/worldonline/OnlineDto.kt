package com.example.multiplayer.worldonline

import kotlinx.serialization.SerialName
import kotlinx.serialization.encodeToString
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Parser kontrak WS /world (LOCKED, sama dengan backend M3/M3.5b).
 * Json { ignoreUnknownKeys = true; encodeDefaults = true } agar field `type` ikut terkirim.
 */
val OnlineJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

// ---------- Client -> Server ----------

@Serializable
data class JoinMessage(
    val type: String = "join",
    @SerialName("zoneId") val zoneId: String
)

@Serializable
data class MoveMessage(
    val type: String = "move",
    val x: Float,
    val y: Float,
    val facing: String,
    val anim: String
)

@Serializable
data class ChatSendMessage(
    val type: String = "chat",
    val channel: String,
    val text: String
)

@Serializable
data class AttackMessage(
    val type: String = "attack",
    val mobId: String
)

@Serializable
data class LeaveMessage(
    val type: String = "leave"
)

// ---------- Server -> Client ----------

@Serializable
data class WelcomeMessage(
    val type: String = "welcome",
    @SerialName("yourId") val yourId: String,
    @SerialName("zoneId") val zoneId: String,
    val x: Float,
    val y: Float
)

@Serializable
data class PlayerDto(
    val id: String,
    val name: String,
    val level: Int = 1,
    val x: Float,
    val y: Float,
    val facing: String = "DOWN",
    val anim: String = "IDLE"
)

@Serializable
data class PlayersSnapshotMessage(
    val type: String = "players_snapshot",
    val players: List<PlayerDto> = emptyList()
)

@Serializable
data class PlayerJoinedMessage(
    val type: String = "player_joined",
    val id: String,
    val name: String,
    val level: Int = 1,
    val x: Float,
    val y: Float,
    val facing: String = "DOWN",
    val anim: String = "IDLE"
)

@Serializable
data class PlayerLeftMessage(
    val type: String = "player_left",
    val id: String
)

@Serializable
data class PlayerUpdateMessage(
    val type: String = "player_update",
    val id: String,
    val x: Float,
    val y: Float,
    val facing: String = "DOWN",
    val anim: String = "IDLE"
)

@Serializable
data class ChatMessage(
    val type: String = "chat",
    val channel: String,
    @SerialName("fromId") val fromId: String,
    @SerialName("fromName") val fromName: String,
    @SerialName("fromLevel") val fromLevel: Int = 1,
    val text: String,
    val ts: Long
)

/** Data mob (dipakai di mobs_snapshot, mob_spawn, dan zone_changed). Tanpa field `type`. */
@Serializable
data class MobDto(
    val id: String,
    val specId: String,
    val x: Float,
    val y: Float,
    val hp: Int,
    val maxHp: Int,
    val facing: String = "DOWN",
    val state: String = "IDLE"
)

@Serializable
data class MobsSnapshotMessage(
    val type: String = "mobs_snapshot",
    val mobs: List<MobDto> = emptyList()
)

@Serializable
data class MobSpawnMessage(
    val type: String = "mob_spawn",
    val mob: MobDto
)

@Serializable
data class MobUpdateMessage(
    val type: String = "mob_update",
    val id: String,
    val x: Float,
    val y: Float,
    val hp: Int,
    val facing: String = "DOWN",
    val state: String = "IDLE"
)

@Serializable
data class MobDamagedMessage(
    val type: String = "mob_damaged",
    val id: String,
    val hp: Int,
    val byId: String,
    val dmg: Int = 0
)

@Serializable
data class MobDiedMessage(
    val type: String = "mob_died",
    val id: String,
    val killerId: String,
    val xp: Int = 0,
    val gold: Int = 0
)

@Serializable
data class ZoneChangedMessage(
    val type: String = "zone_changed",
    val zoneId: String,
    val x: Float,
    val y: Float,
    val players: List<PlayerDto> = emptyList(),
    val mobs: List<MobDto> = emptyList()
)

@Serializable
data class ErrorMessage(
    val type: String = "error",
    val code: String,
    val message: String = ""
)
