package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.aistudio.carracing.ui.RacingViewModel
import com.aistudio.carracing.ui.ScreenState
import com.aistudio.carracing.ui.screens.*

class MainActivity : ComponentActivity() {

    private val viewModel: RacingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val darkColors = darkColorScheme(
                primary = Color(0xFFD0BCFF),
                onPrimary = Color(0xFF381E72),
                primaryContainer = Color(0xFF381E72),
                onPrimaryContainer = Color(0xFFD0BCFF),
                secondary = Color(0xFFFFD700),
                onSecondary = Color(0xFF3B2F00),
                secondaryContainer = Color(0xFF4A3800),
                onSecondaryContainer = Color(0xFFFFE270),
                background = Color(0xFF0A0A0A),
                onBackground = Color(0xFFE6E1E5),
                surface = Color(0xFF1C1B1F),
                onSurface = Color(0xFFE6E1E5),
                surfaceVariant = Color(0xFF49454F),
                onSurfaceVariant = Color(0xFFCAC4D0),
                outline = Color(0xFF49454F)
            )

            MaterialTheme(colorScheme = darkColors) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF0A0A0A)
                ) {
                    ApexRacingApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun ApexRacingApp(viewModel: RacingViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val userStats by viewModel.userStats.collectAsState()
    val selectedVehicleSpec by viewModel.selectedVehicleSpec.collectAsState()
    val selectedVehicleEntity by viewModel.selectedVehicleEntity.collectAsState()
    val selectedTrack by viewModel.selectedTrack.collectAsState()
    val selectedGameMode by viewModel.selectedGameMode.collectAsState()
    val allVehicles by viewModel.allVehicles.collectAsState()
    val raceSummary by viewModel.raceSummary.collectAsState()

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            ScreenState.HOME -> {
                HomeScreen(
                    viewModel = viewModel,
                    userStats = userStats,
                    selectedVehicleSpec = selectedVehicleSpec,
                    selectedVehicleEntity = selectedVehicleEntity,
                    selectedTrack = selectedTrack,
                    selectedGameMode = selectedGameMode
                )
            }
            ScreenState.GARAGE -> {
                GarageScreen(
                    viewModel = viewModel,
                    userStats = userStats,
                    selectedVehicleSpec = selectedVehicleSpec,
                    selectedVehicleEntity = selectedVehicleEntity,
                    allVehicles = allVehicles
                )
            }
            ScreenState.MULTIPLAYER_LOBBY -> {
                MultiplayerLobbyScreen(
                    viewModel = viewModel,
                    selectedVehicleSpec = selectedVehicleSpec
                )
            }
            ScreenState.IN_RACE -> {
                RaceCanvasScreen(
                    viewModel = viewModel,
                    selectedTrack = selectedTrack
                )
            }
            ScreenState.RACE_SUMMARY -> {
                RaceSummaryScreen(
                    viewModel = viewModel,
                    raceSummary = raceSummary
                )
            }
        }
    }
}
