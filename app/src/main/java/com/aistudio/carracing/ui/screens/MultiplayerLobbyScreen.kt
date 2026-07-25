package com.aistudio.carracing.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.carracing.model.OnlineRoom
import com.aistudio.carracing.model.TrackPresets
import com.aistudio.carracing.model.VehicleSpec
import com.aistudio.carracing.ui.RacingViewModel
import com.aistudio.carracing.ui.ScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiplayerLobbyScreen(
    viewModel: RacingViewModel,
    selectedVehicleSpec: VehicleSpec
) {
    val availableRooms by viewModel.multiplayerManager.availableRooms.collectAsState()
    val currentRoom by viewModel.multiplayerManager.currentRoom.collectAsState()
    val roomPlayers by viewModel.multiplayerManager.roomPlayers.collectAsState()

    var showCreateModal by remember { mutableStateOf(false) }
    var roomNameInput by remember { mutableStateOf("") }
    var selectedTrackId by remember { mutableStateOf(TrackPresets.APEX_CIRCUIT.id) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (currentRoom == null) "ONLINE MULTIPLAYER LOBBIES" else currentRoom!!.roomName,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentRoom != null) {
                                viewModel.multiplayerManager.leaveRoom()
                            } else {
                                viewModel.navigateTo(ScreenState.HOME)
                            }
                        },
                        modifier = Modifier.testTag("lobby_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0A0A))
            )
        },
        floatingActionButton = {
            if (currentRoom == null) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateModal = true },
                    containerColor = Color(0xFFD0BCFF),
                    contentColor = Color(0xFF381E72),
                    modifier = Modifier.testTag("create_room_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "CREATE MATCH", fontWeight = FontWeight.Black)
                }
            }
        },
        containerColor = Color(0xFF0A0A0A)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (currentRoom == null) {
                // Room List View
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            color = Color(0xFF161B26),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.Wifi, contentDescription = null, tint = Color(0xFF10B981))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = "GLOBAL RACING NETWORK", fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(text = "Region: Asia-Pacific (24 ms) • 1,420 Racers Online", fontSize = 12.sp, color = Color(0xFF94A3B8))
                                }
                            }
                        }
                    }

                    items(availableRooms) { room ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.multiplayerManager.joinRoom(
                                        room = room,
                                        playerVehicleId = selectedVehicleSpec.id,
                                        playerVehicleName = selectedVehicleSpec.name,
                                        primaryColor = selectedVehicleSpec.defaultPrimaryColor
                                    )
                                }
                                .testTag("room_item_${room.roomId}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF161B26))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = room.roomName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${room.trackName} • Host: ${room.hostName}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        color = Color(0xFF1E293B),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${room.currentPlayers}/${room.maxPlayers}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00E5FF),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.multiplayerManager.joinRoom(
                                                room = room,
                                                playerVehicleId = selectedVehicleSpec.id,
                                                playerVehicleName = selectedVehicleSpec.name,
                                                primaryColor = selectedVehicleSpec.defaultPrimaryColor
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                                    ) {
                                        Text(text = "JOIN", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Joined Room Waiting Room View
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "DRIVERS READY IN LOBBY (${roomPlayers.size}/4)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(roomPlayers) { player ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF161B26))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(player.carColor)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(text = player.name, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text(text = player.vehicleName, fontSize = 12.sp, color = Color(0xFF94A3B8))
                                        }
                                    }

                                    Surface(
                                        color = Color(0xFF10B981).copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Ready",
                                                tint = Color(0xFF10B981),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "READY",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF10B981)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.startRace() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_online_race_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "LAUNCH ONLINE MATCH", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
            }

            // Create Room Modal Dialog
            if (showCreateModal) {
                AlertDialog(
                    onDismissRequest = { showCreateModal = false },
                    title = { Text(text = "CREATE ONLINE ROOM", fontWeight = FontWeight.Black) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = roomNameInput,
                                onValueChange = { roomNameInput = it },
                                label = { Text("Lobby Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.multiplayerManager.createRoom(
                                    roomName = roomNameInput,
                                    trackId = selectedTrackId,
                                    playerVehicleId = selectedVehicleSpec.id,
                                    playerVehicleName = selectedVehicleSpec.name,
                                    primaryColor = selectedVehicleSpec.defaultPrimaryColor
                                )
                                showCreateModal = false
                            }
                        ) {
                            Text("CREATE")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateModal = false }) { Text("CANCEL") }
                    }
                )
            }
        }
    }
}
