package com.example.multiplayer.worldonline

import kotlinx.serialization.SerialName
import kotlinx.serialization.encodeToString
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Parser kontrak WS /world (LOCKED, sama dengan backend M3).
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

@Serializable
data class ErrorMessage(
    val type: String = "error",
    val code: String,
    val message: String = ""
)
