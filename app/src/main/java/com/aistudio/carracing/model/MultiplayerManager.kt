package com.aistudio.carracing.model

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OnlineRoom(
    val roomId: String,
    val roomName: String,
    val trackId: String,
    val trackName: String,
    val maxPlayers: Int = 4,
    val currentPlayers: Int = 3,
    val hostName: String,
    val pingMs: Int,
    val isPrivate: Boolean = false,
    val status: RoomStatus = RoomStatus.WAITING
)

enum class RoomStatus {
    WAITING,
    COUNTDOWN,
    IN_RACE,
    FINISHED
}

data class OnlinePlayer(
    val playerId: String,
    val name: String,
    val vehicleId: String,
    val vehicleName: String,
    val carColor: Color,
    val pingMs: Int,
    val isReady: Boolean,
    val rank: Int = 1
)

class MultiplayerManager {

    private val _availableRooms = MutableStateFlow<List<OnlineRoom>>(emptyList())
    val availableRooms: StateFlow<List<OnlineRoom>> = _availableRooms.asStateFlow()

    private val _currentRoom = MutableStateFlow<OnlineRoom?>(null)
    val currentRoom: StateFlow<OnlineRoom?> = _currentRoom.asStateFlow()

    private val _roomPlayers = MutableStateFlow<List<OnlinePlayer>>(emptyList())
    val roomPlayers: StateFlow<List<OnlinePlayer>> = _roomPlayers.asStateFlow()

    init {
        populateInitialRooms()
    }

    private fun populateInitialRooms() {
        _availableRooms.value = listOf(
            OnlineRoom(
                roomId = "room_8801",
                roomName = "Global Hypercar Sprint #01",
                trackId = TrackPresets.APEX_CIRCUIT.id,
                trackName = TrackPresets.APEX_CIRCUIT.name,
                currentPlayers = 3,
                hostName = "ViperRacer_99",
                pingMs = 28
            ),
            OnlineRoom(
                roomId = "room_4209",
                roomName = "Neo-Tokyo Drift Kings",
                trackId = TrackPresets.NIGHT_CITY.id,
                trackName = TrackPresets.NIGHT_CITY.name,
                currentPlayers = 2,
                hostName = "ApexGamer_JP",
                pingMs = 45
            ),
            OnlineRoom(
                roomId = "room_1105",
                roomName = "Desert Rally Deathmatch",
                trackId = TrackPresets.DUSTY_DUNES.id,
                trackName = TrackPresets.DUSTY_DUNES.name,
                currentPlayers = 3,
                hostName = "SandStormer",
                pingMs = 38
            ),
            OnlineRoom(
                roomId = "room_7712",
                roomName = "Pro League Championship [Tier 1]",
                trackId = TrackPresets.APEX_CIRCUIT.id,
                trackName = TrackPresets.APEX_CIRCUIT.name,
                currentPlayers = 1,
                hostName = "Redline_Ace",
                pingMs = 19
            )
        )
    }

    fun joinRoom(room: OnlineRoom, playerVehicleId: String, playerVehicleName: String, primaryColor: Color) {
        _currentRoom.value = room
        _roomPlayers.value = listOf(
            OnlinePlayer("p_local", "You (Driver)", playerVehicleId, playerVehicleName, primaryColor, pingMs = room.pingMs + 2, isReady = true),
            OnlinePlayer("p_host", room.hostName, "hyperion_v12", "Hyperion V12", Color(0xFF06B6D4), pingMs = room.pingMs, isReady = true),
            OnlinePlayer("p_bot1", "ShadowApex", "drift_phantom", "Phantom Drift Spec", Color(0xFF8B5CF6), pingMs = room.pingMs + 12, isReady = true),
            OnlinePlayer("p_bot2", "TurboGhost", "mud_viper", "Mud Viper Rally", Color(0xFF10B981), pingMs = room.pingMs + 8, isReady = true)
        )
    }

    fun createRoom(roomName: String, trackId: String, playerVehicleId: String, playerVehicleName: String, primaryColor: Color) {
        val track = TrackPresets.getTrack(trackId)
        val newRoom = OnlineRoom(
            roomId = "room_${System.currentTimeMillis() % 10000}",
            roomName = roomName.ifBlank { "Custom Live Lobby" },
            trackId = track.id,
            trackName = track.name,
            currentPlayers = 1,
            hostName = "You (Host)",
            pingMs = 22
        )
        _currentRoom.value = newRoom
        _availableRooms.value = _availableRooms.value + newRoom
        _roomPlayers.value = listOf(
            OnlinePlayer("p_local", "You (Host)", playerVehicleId, playerVehicleName, primaryColor, pingMs = 22, isReady = true),
            OnlinePlayer("p_rival1", "NeonPulse", "cyber_zero", "Cyberpunk Zero", Color(0xFF22D3EE), pingMs = 34, isReady = true),
            OnlinePlayer("p_rival2", "ApexPro_88", "specter_gt", "Specter GT Apex", Color(0xFFDC2626), pingMs = 41, isReady = true),
            OnlinePlayer("p_rival3", "DriftDemon", "drift_phantom", "Phantom Drift Spec", Color(0xFFF59E0B), pingMs = 29, isReady = true)
        )
    }

    fun leaveRoom() {
        _currentRoom.value = null
        _roomPlayers.value = emptyList()
    }
}
