package com.aistudio.carracing.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.aistudio.carracing.data.db.UserStatsEntity
import com.aistudio.carracing.data.db.VehicleEntity
import com.aistudio.carracing.model.TrackPresets
import com.aistudio.carracing.model.TrackSpec
import com.aistudio.carracing.model.VehicleSpec
import com.aistudio.carracing.ui.GameMode
import com.aistudio.carracing.ui.RacingViewModel
import com.aistudio.carracing.ui.ScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RacingViewModel,
    userStats: UserStatsEntity,
    selectedVehicleSpec: VehicleSpec,
    selectedVehicleEntity: VehicleEntity?,
    selectedTrack: TrackSpec,
    selectedGameMode: GameMode
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFD0BCFF), Color(0xFF381E72))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "APEX RACING",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = Color(0xFFE6E1E5),
                            letterSpacing = 1.5.sp
                        )
                    }
                },
                actions = {
                    // Currency & Coin Counter
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF2B2930),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Coins",
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "${userStats.coins}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFFE6E1E5)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0A0A0A)
                )
            )
        },
        containerColor = Color(0xFF0A0A0A)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {
            // 1. Hero Banner Image Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(Color(0xFFD0BCFF).copy(alpha = 0.5f), Color.Transparent)
                        ),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_racing_hero),
                    contentDescription = "Hero Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xEC0A0A0A))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Surface(
                        color = Color(0xFF381E72),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "GT-R PRO LEAGUE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFD0BCFF),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SOPHISTICATED DRIFT & SPEED",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE6E1E5)
                    )
                }
            }

            // 2. Active Car Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF49454F))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = Color(0xFFD0BCFF),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedVehicleSpec.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Color(0xFFE6E1E5)
                            )
                        }
                        Text(
                            text = "${selectedVehicleSpec.category} • Top Speed: ${selectedVehicleSpec.baseTopSpeedKmh.toInt()} km/h",
                            fontSize = 12.sp,
                            color = Color(0xFFCAC4D0)
                        )
                    }

                    Button(
                        onClick = { viewModel.navigateTo(ScreenState.GARAGE) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF381E72)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("garage_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "Garage",
                            tint = Color(0xFFD0BCFF),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GARAGE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6E1E5)
                        )
                    }
                }
            }

            // 3. Mode Selection
            Text(
                text = "SELECT RACE MODE",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFCAC4D0),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeCard(
                    title = "ONLINE",
                    subtitle = "Live Multiplayer",
                    icon = Icons.Default.Public,
                    isSelected = selectedGameMode == GameMode.ONLINE_MULTIPLAYER,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_online_multiplayer"),
                    onClick = { viewModel.selectGameMode(GameMode.ONLINE_MULTIPLAYER) }
                )
                ModeCard(
                    title = "TIME TRIAL",
                    subtitle = "Solo Lap Record",
                    icon = Icons.Default.Timer,
                    isSelected = selectedGameMode == GameMode.TIME_TRIAL,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_time_trial"),
                    onClick = { viewModel.selectGameMode(GameMode.TIME_TRIAL) }
                )
                ModeCard(
                    title = "DRIFT ATTACK",
                    subtitle = "Combo Points",
                    icon = Icons.Default.Whatshot,
                    isSelected = selectedGameMode == GameMode.DRIFT_ATTACK,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_drift_attack"),
                    onClick = { viewModel.selectGameMode(GameMode.DRIFT_ATTACK) }
                )
            }

            // 4. Track Selection Carousel
            Text(
                text = "SELECT CIRCUIT TRACK",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFCAC4D0),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                letterSpacing = 1.sp
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(TrackPresets.ALL_TRACKS) { track ->
                    val isSelected = selectedTrack.id == track.id
                    Card(
                        modifier = Modifier
                            .width(260.dp)
                            .clickable { viewModel.selectTrack(track) }
                            .testTag("track_item_${track.id}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF2B2930) else Color(0xFF1C1B1F)
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(
                            2.dp,
                            Color(0xFFD0BCFF)
                        ) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF49454F))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = when (track.trackSurface) {
                                        com.aistudio.carracing.model.TrackSurface.ASPHALT -> Color(0xFF381E72)
                                        com.aistudio.carracing.model.TrackSurface.NEON_CITY -> Color(0xFF4A3800)
                                        com.aistudio.carracing.model.TrackSurface.DIRT_RALLY -> Color(0xFF49454F)
                                        com.aistudio.carracing.model.TrackSurface.SNOW_ICE -> Color(0xFF2B2930)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = track.trackSurface.name.replace("_", " "),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD0BCFF),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }

                                Text(
                                    text = "${track.lengthKm} KM",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD0BCFF)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = track.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFFE6E1E5)
                            )
                            Text(
                                text = track.location,
                                fontSize = 12.sp,
                                color = Color(0xFFCAC4D0)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = track.previewDescription,
                                fontSize = 11.sp,
                                color = Color(0xFF938F99),
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Action Launch Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedGameMode == GameMode.ONLINE_MULTIPLAYER) {
                    OutlinedButton(
                        onClick = { viewModel.navigateTo(ScreenState.MULTIPLAYER_LOBBY) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("lobby_browser_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFD0BCFF))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = Color(0xFFD0BCFF)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MATCH LOBBIES",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD0BCFF)
                        )
                    }
                }

                Button(
                    onClick = { viewModel.startRace() },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(56.dp)
                        .testTag("start_race_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD0BCFF),
                        contentColor = Color(0xFF381E72)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start Race",
                        tint = Color(0xFF381E72)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "START RACE",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF381E72),
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF2B2930) else Color(0xFF1C1B1F)
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFD0BCFF)) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF49454F))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color(0xFFD0BCFF) else Color(0xFFCAC4D0),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = if (isSelected) Color(0xFFE6E1E5) else Color(0xFFCAC4D0)
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = Color(0xFF938F99),
                textAlign = TextAlign.Center
            )
        }
    }
}
