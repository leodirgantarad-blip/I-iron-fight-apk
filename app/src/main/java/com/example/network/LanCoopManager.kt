package com.example.network

import com.example.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.*
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class DiscoveredLanRoom(
    val roomName: String,
    val hostIp: String,
    val playerCount: Int
)

data class LanStatus(
    val isActive: Boolean = false,
    val isHost: Boolean = false,
    val roomName: String = "",
    val hostIp: String = "",
    val statusMessage: String = ""
)

/**
 * Real LAN Co-op Multiplayer over Wi-Fi/Hotspot:
 * - UDP port 24816 for local room discovery
 * - TCP port 24817 for player state sync & party chat
 */
class LanCoopManager {
    companion object {
        const val UDP_DISCOVERY_PORT = 24816
        const val TCP_GAME_PORT = 24817
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val localPeerId: String = UUID.randomUUID().toString().take(8)

    private val _status = MutableStateFlow(LanStatus())
    val status: StateFlow<LanStatus> = _status.asStateFlow()

    private val _discoveredRooms = MutableStateFlow<List<DiscoveredLanRoom>>(emptyList())
    val discoveredRooms: StateFlow<List<DiscoveredLanRoom>> = _discoveredRooms.asStateFlow()

    private val _peers = MutableStateFlow<Map<String, LanPeerState>>(emptyMap())
    val peers: StateFlow<Map<String, LanPeerState>> = _peers.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<LanChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<LanChatMessage>> = _chatMessages.asStateFlow()

    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var clientWriter: PrintWriter? = null
    private val hostClients = ConcurrentHashMap<String, PrintWriter>()
    private var hostJob: Job? = null
    private var discoveryJob: Job? = null
    private var broadcastJob: Job? = null

    fun getLocalIpAddress(): String {
        return runCatching {
            NetworkInterface.getNetworkInterfaces().toList()
                .flatMap { it.inetAddresses.toList() }
                .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
                ?.hostAddress ?: "127.0.0.1"
        }.getOrDefault("127.0.0.1")
    }

    fun startDiscoveryScan() {
        discoveryJob?.cancel()
        _discoveredRooms.value = emptyList()
        discoveryJob = scope.launch {
            runCatching {
                DatagramSocket(UDP_DISCOVERY_PORT).use { sock ->
                    sock.soTimeout = 1500
                    val buf = ByteArray(512)
                    val found = LinkedHashMap<String, DiscoveredLanRoom>()
                    while (isActive) {
                        val packet = DatagramPacket(buf, buf.size)
                        try {
                            sock.receive(packet)
                            val raw = String(packet.data, 0, packet.length)
                            val obj = JSONObject(raw)
                            if (obj.optString("type") == "IRON_FIGHT_ROOM") {
                                val ip = packet.address.hostAddress ?: continue
                                found[ip] = DiscoveredLanRoom(
                                    roomName = obj.optString("room", "Ars Tavern"),
                                    hostIp = ip,
                                    playerCount = obj.optInt("players", 1)
                                )
                                _discoveredRooms.value = found.values.toList()
                            }
                        } catch (_: SocketTimeoutException) {
                            // keep scanning
                        }
                    }
                }
            }
        }
    }

    fun stopDiscoveryScan() {
        discoveryJob?.cancel()
        discoveryJob = null
    }

    fun hostRoom(roomName: String) {
        disconnect()
        val ip = getLocalIpAddress()
        _status.value = LanStatus(
            isActive = true,
            isHost = true,
            roomName = roomName,
            hostIp = ip,
            statusMessage = "Hosting at $ip:$TCP_GAME_PORT"
        )
        addChatMessage("System", "LAN Room '$roomName' opened ($ip)", true)

        hostJob = scope.launch {
            runCatching {
                val ss = ServerSocket(TCP_GAME_PORT)
                serverSocket = ss
                while (isActive) {
                    val sock = ss.accept()
                    val cid = UUID.randomUUID().toString().take(6)
                    val writer = PrintWriter(sock.getOutputStream(), true)
                    hostClients[cid] = writer
                    launch { handleIncomingStream(sock, cid, isHostSide = true) }
                }
            }.onFailure { err ->
                _status.value = _status.value.copy(statusMessage = "Host error: ${err.message}")
            }
        }

        broadcastJob = scope.launch {
            runCatching {
                DatagramSocket().use { udp ->
                    udp.broadcast = true
                    while (isActive) {
                        val payload = JSONObject().apply {
                            put("type", "IRON_FIGHT_ROOM")
                            put("room", roomName)
                            put("players", 1 + _peers.value.size)
                        }.toString().toByteArray()
                        val pkt = DatagramPacket(
                            payload, payload.size,
                            InetAddress.getByName("255.255.255.255"),
                            UDP_DISCOVERY_PORT
                        )
                        runCatching { udp.send(pkt) }
                        delay(1200L)
                    }
                }
            }
        }
    }

    fun joinRoom(hostIp: String, onConnected: () -> Unit = {}, onError: (String) -> Unit = {}) {
        disconnect()
        _status.value = LanStatus(
            isActive = true,
            isHost = false,
            roomName = hostIp,
            hostIp = hostIp,
            statusMessage = "Connecting to $hostIp..."
        )
        hostJob = scope.launch {
            try {
                val sock = Socket()
                sock.connect(InetSocketAddress(hostIp, TCP_GAME_PORT), 4000)
                clientSocket = sock
                clientWriter = PrintWriter(sock.getOutputStream(), true)
                _status.value = _status.value.copy(statusMessage = "Connected to $hostIp")
                addChatMessage("System", "Joined LAN party at $hostIp", true)
                withContext(Dispatchers.Main) { onConnected() }
                handleIncomingStream(sock, "host", isHostSide = false)
            } catch (e: Exception) {
                _status.value = LanStatus(statusMessage = "Failed: ${e.message}")
                withContext(Dispatchers.Main) { onError(e.message ?: "Connection failed") }
            }
        }
    }

    private fun handleIncomingStream(sock: Socket, clientId: String, isHostSide: Boolean) {
        try {
            val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
            while (true) {
                val line = reader.readLine() ?: break
                processLine(line, senderClientId = clientId, relayFromHost = isHostSide)
            }
        } catch (_: Exception) {
        } finally {
            hostClients.remove(clientId)
            runCatching { sock.close() }
        }
    }

    private fun processLine(line: String, senderClientId: String, relayFromHost: Boolean) {
        runCatching {
            val obj = JSONObject(line)
            when (obj.optString("kind")) {
                "state" -> {
                    val pid = obj.getString("id")
                    if (pid != localPeerId) {
                        val appearance = CharacterAppearance(
                            gender = CharacterGender.entries.firstOrNull { it.id == obj.optString("gender") } ?: CharacterGender.MALE,
                            hairStyle = HairStyle.entries.firstOrNull { it.id == obj.optString("hairStyle") } ?: HairStyle.SHORT,
                            outfitStyle = OutfitStyle.entries.firstOrNull { it.id == obj.optString("outfit") } ?: OutfitStyle.DEFAULT,
                            accessory = HeroAccessory.entries.firstOrNull { it.id == obj.optString("acc") } ?: HeroAccessory.NONE
                        )
                        val peer = LanPeerState(
                            peerId = pid,
                            name = obj.optString("name", "Ally"),
                            path = HeroPath.entries.firstOrNull { it.id == obj.optString("path") } ?: HeroPath.SWORD,
                            skin = SkinTone.entries.firstOrNull { it.id == obj.optInt("skin", 1) } ?: SkinTone.SKIN_1,
                            hair = HairColor.entries.firstOrNull { it.id == obj.optString("hair") } ?: HairColor.BROWN,
                            zoneId = ZoneId.entries.firstOrNull { it.id == obj.optString("zone") } ?: ZoneId.ARS,
                            x = obj.optDouble("x", 300.0).toFloat(),
                            y = obj.optDouble("y", 300.0).toFloat(),
                            facing = Direction.entries.firstOrNull { it.id == obj.optString("dir") } ?: Direction.DOWN,
                            animState = runCatching { PlayerAnimState.valueOf(obj.optString("anim", "IDLE")) }.getOrDefault(PlayerAnimState.IDLE),
                            appearance = appearance
                        )
                        _peers.value = _peers.value.toMutableMap().apply { put(pid, peer) }
                    }
                }
                "chat" -> {
                    addChatMessage(obj.optString("sender", "Ally"), obj.optString("text", ""), false)
                }
            }
            if (relayFromHost) {
                hostClients.forEach { (id, writer) ->
                    if (id != senderClientId) writer.println(line)
                }
            }
        }
    }

    fun sendPlayerState(
        name: String,
        path: HeroPath,
        skin: SkinTone,
        hair: HairColor,
        zoneId: ZoneId,
        x: Float,
        y: Float,
        facing: Direction,
        animState: PlayerAnimState,
        appearance: CharacterAppearance = CharacterAppearance()
    ) {
        if (!_status.value.isActive) return
        val json = JSONObject().apply {
            put("kind", "state")
            put("id", localPeerId)
            put("name", name)
            put("path", path.id)
            put("skin", skin.id)
            put("hair", hair.id)
            put("zone", zoneId.id)
            put("x", x.toDouble())
            put("y", y.toDouble())
            put("dir", facing.id)
            put("anim", animState.name)
            put("gender", appearance.gender.id)
            put("hairStyle", appearance.hairStyle.id)
            put("outfit", appearance.outfitStyle.id)
            put("acc", appearance.accessory.id)
        }.toString()
        scope.launch { broadcastRaw(json) }
    }

    fun sendChat(sender: String, text: String) {
        if (text.isBlank()) return
        addChatMessage(sender, text.trim(), false)
        if (!_status.value.isActive) return
        val json = JSONObject().apply {
            put("kind", "chat")
            put("sender", sender)
            put("text", text.trim())
        }.toString()
        scope.launch { broadcastRaw(json) }
    }

    private fun broadcastRaw(line: String) {
        if (_status.value.isHost) {
            hostClients.values.forEach { runCatching { it.println(line) } }
        } else {
            runCatching { clientWriter?.println(line) }
        }
    }

    private fun addChatMessage(sender: String, text: String, isSystem: Boolean) {
        val msg = LanChatMessage(UUID.randomUUID().toString().take(8), sender, text, isSystem)
        _chatMessages.value = (_chatMessages.value + msg).takeLast(30)
    }

    fun disconnect() {
        stopDiscoveryScan()
        broadcastJob?.cancel(); broadcastJob = null
        hostJob?.cancel(); hostJob = null
        runCatching { serverSocket?.close() }; serverSocket = null
        runCatching { clientSocket?.close() }; clientSocket = null
        clientWriter = null
        hostClients.clear()
        _peers.value = emptyMap()
        _status.value = LanStatus()
    }
}
