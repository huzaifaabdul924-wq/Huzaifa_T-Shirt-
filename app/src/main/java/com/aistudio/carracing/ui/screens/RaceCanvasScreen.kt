package com.aistudio.carracing.ui.screens

import android.view.MotionEvent
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.carracing.model.PhysicsVehicle
import com.aistudio.carracing.model.TrackSpec
import com.aistudio.carracing.ui.RacingViewModel
import kotlin.math.*

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RaceCanvasScreen(
    viewModel: RacingViewModel,
    selectedTrack: TrackSpec
) {
    val tickTrigger by viewModel.raceTickTrigger.collectAsState()
    val player = viewModel.playerCar
    val rivals = viewModel.rivalCars

    var isNitroPressed by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFF090D14)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. 60FPS Compose Canvas Race Simulator
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("race_canvas")
            ) {
                // Background Terrain
                drawRect(color = selectedTrack.grassColor)

                // Draw Track Road Asphalt & Curbs
                drawTrackCircuit(track = selectedTrack)

                if (player != null) {
                    // Draw Skid Marks
                    player.skidMarks.forEach { skid ->
                        drawLine(
                            color = skid.color,
                            start = skid.start,
                            end = skid.end,
                            strokeWidth = 10f
                        )
                    }

                    // Draw Smoke & Nitro Particles
                    player.particles.forEach { p ->
                        drawCircle(
                            color = p.color.copy(alpha = p.life),
                            radius = p.radius,
                            center = Offset(p.x, p.y)
                        )
                    }

                    // Draw Rivals First
                    rivals.forEach { rival ->
                        drawVehicle(rival)
                    }

                    // Draw Player Vehicle
                    drawVehicle(player)
                }
            }

            // 2. HUD Top Overlay Bar
            if (player != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    // Left: Lap Counter & Position Badge
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xDD0F172A),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "POS: ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF94A3B8)
                                )
                                Text(
                                    text = "${player.state.racePosition} / ${rivals.size + 1}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = when (player.state.racePosition) {
                                        1 -> Color(0xFFF59E0B)
                                        2 -> Color(0xFFE2E8F0)
                                        3 -> Color(0xFFB45309)
                                        else -> Color.White
                                    }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xDD0F172A)
                        ) {
                            Text(
                                text = "LAP ${player.state.currentLap} / ${selectedTrack.defaultLaps}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Middle: Mini-Map Circuit Radar
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xEE090D14))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Scale down track waypoints into mini-map space
                            val scaleX = size.width / 1200f
                            val scaleY = size.height / 800f

                            val trackPath = Path()
                            selectedTrack.aiWaypoints.forEachIndexed { i, pt ->
                                val mapX = pt.x * scaleX
                                val mapY = pt.y * scaleY
                                if (i == 0) trackPath.moveTo(mapX, mapY) else trackPath.lineTo(mapX, mapY)
                            }
                            drawPath(path = trackPath, color = Color(0xFF475569), style = Stroke(width = 3f))

                            // Draw Rivals
                            rivals.forEach { rival ->
                                drawCircle(
                                    color = rival.primaryColor,
                                    radius = 4f,
                                    center = Offset(rival.state.x * scaleX, rival.state.y * scaleY)
                                )
                            }

                            // Draw Player
                            drawCircle(
                                color = Color(0xFF00E5FF),
                                radius = 6f,
                                center = Offset(player.state.x * scaleX, player.state.y * scaleY)
                            )
                        }
                    }

                    // Right: Pause / Exit Button
                    IconButton(
                        onClick = { viewModel.stopRace() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xDD0F172A))
                            .testTag("exit_race_button")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Exit Race", tint = Color.White)
                    }
                }

                // 3. Active Drift Point Counter Banner
                if (player.state.isDrifting) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xEE8B5CF6),
                            border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFF59E0B))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Whatshot, contentDescription = null, tint = Color(0xFFF59E0B))
                                Text(
                                    text = "DRIFT +${player.state.currentDriftScore}  (x%.1f)".format(player.state.driftComboMultiplier),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // 4. Bottom Controls & Speedometer Cluster HUD
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Speedometer Gauge Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Left Touch Steer Controls
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TouchControlButton(
                                label = "◀",
                                modifier = Modifier
                                    .size(68.dp)
                                    .testTag("steer_left_button"),
                                onTouch = { pressed -> viewModel.inputSteer = if (pressed) -1f else 0f }
                            )
                            TouchControlButton(
                                label = "▶",
                                modifier = Modifier
                                    .size(68.dp)
                                    .testTag("steer_right_button"),
                                onTouch = { pressed -> viewModel.inputSteer = if (pressed) 1f else 0f }
                            )
                        }

                        // Middle Speedometer Gauge
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xEE0F172A))
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${(player.state.speed * 18).toInt()}",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(text = "KM / H", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "GEAR ${player.state.currentGear} • ${player.state.rpm} RPM",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }

                        // Right Gas, Brake & Nitro Controls
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                            // Nitro Button
                            TouchControlButton(
                                label = "⚡",
                                isPrimary = true,
                                modifier = Modifier
                                    .size(60.dp)
                                    .testTag("nitro_button"),
                                onTouch = { pressed -> viewModel.inputNitro = pressed }
                            )

                            // Brake
                            TouchControlButton(
                                label = "🛑",
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("brake_button"),
                                onTouch = { pressed -> viewModel.inputBrake = if (pressed) 1f else 0f }
                            )

                            // Throttle / Gas
                            TouchControlButton(
                                label = "🏎️",
                                isPrimary = true,
                                modifier = Modifier
                                    .size(72.dp)
                                    .testTag("gas_button"),
                                onTouch = { pressed -> viewModel.inputThrottle = if (pressed) 1f else 0f }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TouchControlButton(
    label: String,
    isPrimary: Boolean = false,
    modifier: Modifier = Modifier,
    onTouch: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (isPressed) {
                    if (isPrimary) Color(0xFFDC2626) else Color(0xFF334155)
                } else {
                    if (isPrimary) Color(0xEE00E5FF) else Color(0xDD1E293B)
                }
            )
            .border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape)
            .pointerInteropFilter { event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        isPressed = true
                        onTouch(true)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        isPressed = false
                        onTouch(false)
                        true
                    }
                    else -> false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = if (isPrimary) Color.Black else Color.White
        )
    }
}

private fun DrawScope.drawTrackCircuit(track: TrackSpec) {
    // Road Asphalt
    val roadPath = Path()
    track.aiWaypoints.forEachIndexed { i, pt ->
        if (i == 0) roadPath.moveTo(pt.x, pt.y) else roadPath.lineTo(pt.x, pt.y)
    }
    roadPath.close()

    // Outer Red/White Curb border
    drawPath(
        path = roadPath,
        color = track.curbColorPrimary,
        style = Stroke(width = 175f)
    )

    // Inner Road Tarmac
    drawPath(
        path = roadPath,
        color = track.asphaltColor,
        style = Stroke(width = 150f)
    )

    // Dashed Center Line
    drawPath(
        path = roadPath,
        color = Color(0xAAFFFFFF),
        style = Stroke(width = 3f)
    )

    // Finish Line Grid
    val startPt = track.startPosition
    drawLine(
        color = Color.White,
        start = Offset(startPt.x, startPt.y - 75f),
        end = Offset(startPt.x, startPt.y + 75f),
        strokeWidth = 12f
    )
}

private fun DrawScope.drawVehicle(vehicle: PhysicsVehicle) {
    rotate(degrees = Math.toDegrees(vehicle.state.headingRad.toDouble()).toFloat(), pivot = Offset(vehicle.state.x, vehicle.state.y)) {
        val cX = vehicle.state.x
        val cY = vehicle.state.y

        // Underglow Neon Light
        if (vehicle.isUnderglowEnabled) {
            drawCircle(
                color = vehicle.underglowColor.copy(alpha = 0.5f),
                radius = 30f,
                center = Offset(cX, cY)
            )
        }

        // Body Chassis
        val carW = 38f
        val carH = 20f

        // Wheels
        drawRoundRect(vehicle.rimColor, Offset(cX + 8f, cY - carH / 2f - 3f), Size(8f, 4f), CornerRadius(2f))
        drawRoundRect(vehicle.rimColor, Offset(cX + 8f, cY + carH / 2f - 1f), Size(8f, 4f), CornerRadius(2f))
        drawRoundRect(vehicle.rimColor, Offset(cX - 14f, cY - carH / 2f - 3f), Size(8f, 4f), CornerRadius(2f))
        drawRoundRect(vehicle.rimColor, Offset(cX - 14f, cY + carH / 2f - 1f), Size(8f, 4f), CornerRadius(2f))

        // Body Shell
        val bodyPath = Path().apply {
            moveTo(cX + 18f, cY)
            lineTo(cX - 16f, cY - 10f)
            lineTo(cX - 18f, cY + 10f)
            close()
        }
        drawPath(path = bodyPath, color = vehicle.primaryColor)

        // Glass Dome
        drawOval(
            color = Color(0xDD0F172A),
            topLeft = Offset(cX - 6f, cY - 5f),
            size = Size(14f, 10f)
        )
    }
}
