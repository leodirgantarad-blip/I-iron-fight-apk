package com.ironfight.server.world

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Json untuk kontrak /world. Discriminator default-nya "type", jadi tiap pesan punya field "type".
 * Tidak ada ignoreUnknownKeys=false: field tambahan dari client diabaikan.
 */
val WorldJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

private val FACINGS = setOf("UP", "DOWN", "LEFT", "RIGHT")
private val ANIMS = setOf("IDLE", "WALK", "ATTACK", "HIT")

fun normalizeFacing(value: String): String = if (value in FACINGS) value else "DOWN"
fun normalizeAnim(value: String): String = if (value in ANIMS) value else "IDLE"

// ---------- Client -> Server ----------

@Serializable
sealed interface ClientMessage

@Serializable
@SerialName("join")
data class JoinRequest(val zoneId: String) : ClientMessage

@Serializable
@SerialName("move")
data class MoveRequest(
    val x: Double,
    val y: Double,
    val facing: String = "DOWN",
    val anim: String = "IDLE"
) : ClientMessage

@Serializable
@SerialName("chat")
data class ChatRequest(
    val channel: String = "LOCAL",
    val text: String = ""
) : ClientMessage

@Serializable
@SerialName("attack")
data class AttackRequest(val mobId: String = "") : ClientMessage

@Serializable
@SerialName("leave")
data object LeaveRequest : ClientMessage

// ---------- Server -> Client ----------

@Serializable
sealed interface ServerMessage

/** Data pemain untuk players_snapshot dan zone_changed (tanpa field "type"). */
@Serializable
data class PlayerView(
    val id: String,
    val name: String,
    val level: Int,
    val x: Double,
    val y: Double,
    val facing: String,
    val anim: String
)

/** Data mob untuk mobs_snapshot, mob_spawn, dan zone_changed (tanpa field "type"). */
@Serializable
data class MobView(
    val id: String,
    val specId: String,
    val x: Double,
    val y: Double,
    val hp: Int,
    val maxHp: Int,
    val facing: String,
    val state: String
)

@Serializable
@SerialName("welcome")
data class Welcome(
    val yourId: String,
    val zoneId: String,
    val x: Double,
    val y: Double
) : ServerMessage

@Serializable
@SerialName("players_snapshot")
data class PlayersSnapshot(val players: List<PlayerView>) : ServerMessage

@Serializable
@SerialName("player_joined")
data class PlayerJoined(
    val id: String,
    val name: String,
    val level: Int,
    val x: Double,
    val y: Double,
    val facing: String,
    val anim: String
) : ServerMessage

@Serializable
@SerialName("player_left")
data class PlayerLeft(val id: String) : ServerMessage

@Serializable
@SerialName("player_update")
data class PlayerUpdate(
    val id: String,
    val x: Double,
    val y: Double,
    val facing: String,
    val anim: String
) : ServerMessage

@Serializable
@SerialName("chat")
data class ServerChat(
    val channel: String,
    val fromId: String,
    val fromName: String,
    val fromLevel: Int,
    val text: String,
    val ts: Long
) : ServerMessage

@Serializable
@SerialName("mobs_snapshot")
data class MobsSnapshot(val mobs: List<MobView>) : ServerMessage

@Serializable
@SerialName("mob_spawn")
data class MobSpawn(val mob: MobView) : ServerMessage

@Serializable
@SerialName("mob_update")
data class MobUpdate(
    val id: String,
    val x: Double,
    val y: Double,
    val hp: Int,
    val facing: String,
    val state: String
) : ServerMessage

@Serializable
@SerialName("mob_damaged")
data class MobDamaged(
    val id: String,
    val hp: Int,
    val byId: String,
    val dmg: Int
) : ServerMessage

@Serializable
@SerialName("mob_died")
data class MobDied(
    val id: String,
    val killerId: String,
    val xp: Int,
    val gold: Int
) : ServerMessage

@Serializable
@SerialName("zone_changed")
data class ZoneChanged(
    val zoneId: String,
    val x: Double,
    val y: Double,
    val players: List<PlayerView>,
    val mobs: List<MobView>
) : ServerMessage

@Serializable
@SerialName("error")
data class ErrorMessage(
    val code: String,
    val message: String
) : ServerMessage

fun encodeServer(message: ServerMessage): String =
    WorldJson.encodeToString(ServerMessage.serializer(), message)
