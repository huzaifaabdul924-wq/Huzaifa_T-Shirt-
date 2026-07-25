package com.aistudio.carracing.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class TrackCheckpoint(
    val id: Int,
    val position: Offset,
    val width: Float = 160f,
    val angleRad: Float = 0f
)

data class TrackSpec(
    val id: String,
    val name: String,
    val location: String,
    val lengthKm: Float,
    val defaultLaps: Int,
    val trackSurface: TrackSurface,
    val asphaltColor: Color,
    val curbColorPrimary: Color,
    val curbColorSecondary: Color,
    val grassColor: Color,
    val gripFactor: Float, // 1.0 = Asphalt, 0.75 = Dirt, 0.55 = Ice
    val checkpoints: List<TrackCheckpoint>,
    val aiWaypoints: List<Offset>,
    val startPosition: Offset,
    val startAngleRad: Float,
    val previewDescription: String
)

enum class TrackSurface {
    ASPHALT,
    NEON_CITY,
    DIRT_RALLY,
    SNOW_ICE
}

object TrackPresets {
    // Generate closed circuit track waypoints in 2D space (canvas width ~1200x800 space)
    val APEX_CIRCUIT = TrackSpec(
        id = "apex_circuit",
        name = "Apex International Circuit",
        location = "Monaco Coastal Pass",
        lengthKm = 3.2f,
        defaultLaps = 3,
        trackSurface = TrackSurface.ASPHALT,
        asphaltColor = Color(0xFF222630),
        curbColorPrimary = Color(0xFFEF4444), // Red
        curbColorSecondary = Color(0xFFFFFFFF), // White
        grassColor = Color(0xFF15803D), // Lush Green
        gripFactor = 1.0f,
        startPosition = Offset(250f, 650f),
        startAngleRad = 0f, // facing right
        checkpoints = listOf(
            TrackCheckpoint(0, Offset(250f, 650f), angleRad = 0f),
            TrackCheckpoint(1, Offset(800f, 650f), angleRad = 0f),
            TrackCheckpoint(2, Offset(1050f, 450f), angleRad = -0.78f),
            TrackCheckpoint(3, Offset(900f, 200f), angleRad = -3.14f),
            TrackCheckpoint(4, Offset(500f, 150f), angleRad = -3.14f),
            TrackCheckpoint(5, Offset(150f, 350f), angleRad = 1.57f)
        ),
        aiWaypoints = listOf(
            Offset(250f, 650f),
            Offset(500f, 650f),
            Offset(800f, 650f),
            Offset(1020f, 520f),
            Offset(1050f, 350f),
            Offset(900f, 200f),
            Offset(700f, 150f),
            Offset(450f, 150f),
            Offset(200f, 220f),
            Offset(150f, 380f),
            Offset(180f, 550f),
            Offset(250f, 650f)
        ),
        previewDescription = "High-speed tarmac layout with wide sweeping turns and a technical chicane."
    )

    val NIGHT_CITY = TrackSpec(
        id = "night_city",
        name = "Neo-Tokyo Cyber Ring",
        location = "Downtown Neon Highway",
        lengthKm = 2.8f,
        defaultLaps = 3,
        trackSurface = TrackSurface.NEON_CITY,
        asphaltColor = Color(0xFF0F172A),
        curbColorPrimary = Color(0xFF06B6D4), // Cyan
        curbColorSecondary = Color(0xFFF43F5E), // Neon Pink
        grassColor = Color(0xFF020617), // Midnight urban dark
        gripFactor = 0.92f,
        startPosition = Offset(200f, 600f),
        startAngleRad = 0f,
        checkpoints = listOf(
            TrackCheckpoint(0, Offset(200f, 600f), angleRad = 0f),
            TrackCheckpoint(1, Offset(850f, 600f), angleRad = 0f),
            TrackCheckpoint(2, Offset(950f, 300f), angleRad = -1.57f),
            TrackCheckpoint(3, Offset(600f, 180f), angleRad = -3.14f),
            TrackCheckpoint(4, Offset(200f, 300f), angleRad = 1.57f)
        ),
        aiWaypoints = listOf(
            Offset(200f, 600f),
            Offset(500f, 600f),
            Offset(850f, 600f),
            Offset(980f, 450f),
            Offset(950f, 300f),
            Offset(800f, 180f),
            Offset(600f, 180f),
            Offset(350f, 180f),
            Offset(180f, 300f),
            Offset(180f, 480f),
            Offset(200f, 600f)
        ),
        previewDescription = "Slick street circuit surrounded by glowing skyscrapers. High drift potential."
    )

    val DUSTY_DUNES = TrackSpec(
        id = "dusty_dunes",
        name = "Sahara Rally Pass",
        location = "Desert Canyon Trail",
        lengthKm = 4.1f,
        defaultLaps = 3,
        trackSurface = TrackSurface.DIRT_RALLY,
        asphaltColor = Color(0xFF78350F), // Warm dirt
        curbColorPrimary = Color(0xFFD97706), // Amber
        curbColorSecondary = Color(0xFFFEF3C7), // Sand
        grassColor = Color(0xFF451A03), // Canyon sand
        gripFactor = 0.75f,
        startPosition = Offset(220f, 620f),
        startAngleRad = 0f,
        checkpoints = listOf(
            TrackCheckpoint(0, Offset(220f, 620f), angleRad = 0f),
            TrackCheckpoint(1, Offset(750f, 620f), angleRad = 0f),
            TrackCheckpoint(2, Offset(1000f, 400f), angleRad = -0.8f),
            TrackCheckpoint(3, Offset(700f, 200f), angleRad = -3.14f),
            TrackCheckpoint(4, Offset(250f, 250f), angleRad = 1.57f)
        ),
        aiWaypoints = listOf(
            Offset(220f, 620f),
            Offset(500f, 620f),
            Offset(750f, 620f),
            Offset(980f, 500f),
            Offset(1000f, 400f),
            Offset(880f, 250f),
            Offset(700f, 200f),
            Offset(450f, 200f),
            Offset(220f, 250f),
            Offset(180f, 450f),
            Offset(220f, 620f)
        ),
        previewDescription = "Loose gravel and dirt trail demanding continuous throttle management."
    )

    val ALL_TRACKS = listOf(APEX_CIRCUIT, NIGHT_CITY, DUSTY_DUNES)

    fun getTrack(id: String): TrackSpec {
        return ALL_TRACKS.find { it.id == id } ?: APEX_CIRCUIT
    }
}
