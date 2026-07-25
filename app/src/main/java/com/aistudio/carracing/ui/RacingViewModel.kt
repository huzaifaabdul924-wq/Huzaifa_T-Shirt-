package com.aistudio.carracing.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.carracing.data.db.AppDatabase
import com.aistudio.carracing.data.db.UserStatsEntity
import com.aistudio.carracing.data.db.VehicleEntity
import com.aistudio.carracing.data.repository.PartType
import com.aistudio.carracing.data.repository.RacingRepository
import com.aistudio.carracing.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ScreenState {
    object HOME : ScreenState()
    object GARAGE : ScreenState()
    object MULTIPLAYER_LOBBY : ScreenState()
    object IN_RACE : ScreenState()
    object RACE_SUMMARY : ScreenState()
}

enum class GameMode {
    ONLINE_MULTIPLAYER,
    TIME_TRIAL,
    DRIFT_ATTACK
}

data class RaceSummaryData(
    val rankPosition: Int,
    val totalTimeMillis: Long,
    val bestLapMillis: Long,
    val driftScore: Int,
    val coinsEarned: Int,
    val isNewRecord: Boolean
)

class RacingViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = RacingRepository(db.racingDao())
    val multiplayerManager = MultiplayerManager()
    val soundEngine = SoundEngine()

    private val _currentScreen = MutableStateFlow<ScreenState>(ScreenState.HOME)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    private val _selectedGameMode = MutableStateFlow(GameMode.ONLINE_MULTIPLAYER)
    val selectedGameMode: StateFlow<GameMode> = _selectedGameMode.asStateFlow()

    private val _selectedTrack = MutableStateFlow(TrackPresets.APEX_CIRCUIT)
    val selectedTrack: StateFlow<TrackSpec> = _selectedTrack.asStateFlow()

    val userStats: StateFlow<UserStatsEntity> = repository.userStats
        .map { it ?: UserStatsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserStatsEntity())

    val allVehicles: StateFlow<List<VehicleEntity>> = repository.allVehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active vehicle details
    private val _selectedVehicleSpec = MutableStateFlow(VehiclePresets.ALL_VEHICLES.first())
    val selectedVehicleSpec: StateFlow<VehicleSpec> = _selectedVehicleSpec.asStateFlow()

    private val _selectedVehicleEntity = MutableStateFlow<VehicleEntity?>(null)
    val selectedVehicleEntity: StateFlow<VehicleEntity?> = _selectedVehicleEntity.asStateFlow()

    // Active Physics Simulation
    private var raceLoopJob: Job? = null
    var playerCar: PhysicsVehicle? = null
    val rivalCars = mutableListOf<PhysicsVehicle>()

    private val _raceTickTrigger = MutableStateFlow(0L)
    val raceTickTrigger: StateFlow<Long> = _raceTickTrigger.asStateFlow()

    private val _raceSummary = MutableStateFlow<RaceSummaryData?>(null)
    val raceSummary: StateFlow<RaceSummaryData?> = _raceSummary.asStateFlow()

    // Controls input state
    var inputThrottle = 0f
    var inputBrake = 0f
    var inputSteer = 0f
    var inputNitro = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.initializeDefaultsIfEmpty()
        }

        // Observe active vehicle updates
        viewModelScope.launch {
            combine(userStats, allVehicles) { stats, vehicles ->
                val activeId = stats.activeVehicleId
                val spec = VehiclePresets.getSpec(activeId)
                val entity = vehicles.find { it.vehicleId == activeId }
                Pair(spec, entity)
            }.collect { (spec, entity) ->
                _selectedVehicleSpec.value = spec
                _selectedVehicleEntity.value = entity
            }
        }
    }

    fun navigateTo(screen: ScreenState) {
        _currentScreen.value = screen
    }

    fun selectTrack(track: TrackSpec) {
        _selectedTrack.value = track
    }

    fun selectGameMode(mode: GameMode) {
        _selectedGameMode.value = mode
    }

    fun selectVehicleForGarage(vehicleId: String) {
        val spec = VehiclePresets.getSpec(vehicleId)
        _selectedVehicleSpec.value = spec
        viewModelScope.launch(Dispatchers.IO) {
            repository.setActiveVehicle(vehicleId)
        }
    }

    fun unlockVehicle(spec: VehicleSpec) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.unlockVehicle(spec)
        }
    }

    fun updateVehicleCustomization(
        primaryColor: Color,
        accentColor: Color,
        rimColor: Color,
        underglowColor: Color,
        isUnderglowEnabled: Boolean,
        spoilerIndex: Int
    ) {
        val entity = _selectedVehicleEntity.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateVehicleCustomization(
                entity.copy(
                    primaryColorHex = primaryColor.toArgb().toLong(),
                    accentColorHex = accentColor.toArgb().toLong(),
                    rimColorHex = rimColor.toArgb().toLong(),
                    underglowColorHex = underglowColor.toArgb().toLong(),
                    isUnderglowEnabled = isUnderglowEnabled,
                    spoilerIndex = spoilerIndex
                )
            )
        }
    }

    fun upgradePart(partType: PartType, costCoins: Int) {
        val spec = _selectedVehicleSpec.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.upgradeVehiclePart(spec.id, partType, costCoins)
        }
    }

    fun startRace() {
        val track = _selectedTrack.value
        val spec = _selectedVehicleSpec.value
        val entity = _selectedVehicleEntity.value

        val pColor = entity?.primaryColorHex?.let { Color(it.toInt()) } ?: spec.defaultPrimaryColor
        val aColor = entity?.accentColorHex?.let { Color(it.toInt()) } ?: spec.defaultAccentColor
        val rColor = entity?.rimColorHex?.let { Color(it.toInt()) } ?: Color.LightGray
        val uColor = entity?.underglowColorHex?.let { Color(it.toInt()) } ?: Color.Transparent

        // Setup Player Car
        playerCar = PhysicsVehicle(
            id = "player_1",
            isPlayer = true,
            driverName = "You",
            spec = spec,
            primaryColor = pColor,
            accentColor = aColor,
            rimColor = rColor,
            underglowColor = uColor,
            isUnderglowEnabled = entity?.isUnderglowEnabled ?: false,
            engineLevel = entity?.engineLevel ?: 1,
            handlingLevel = entity?.handlingLevel ?: 1,
            brakeLevel = entity?.brakeLevel ?: 1,
            nitroLevel = entity?.nitroLevel ?: 1,
            initialX = track.startPosition.x,
            initialY = track.startPosition.y,
            initialAngleRad = track.startAngleRad
        )

        // Setup 3 Network AI Rivals
        rivalCars.clear()
        val rivalPresets = listOf(
            Triple("ApexPro_88", VehiclePresets.ALL_VEHICLES[2], Color(0xFF06B6D4)), // Hyperion
            Triple("DriftKing_JP", VehiclePresets.ALL_VEHICLES[1], Color(0xFF8B5CF6)), // Drift Phantom
            Triple("MudRacer", VehiclePresets.ALL_VEHICLES[3], Color(0xFF10B981))  // Mud Viper
        )

        rivalPresets.forEachIndexed { index, (name, rSpec, rColor) ->
            val offsetPosY = track.startPosition.y + (index + 1) * 35f - 50f
            val offsetPosX = track.startPosition.x - (index + 1) * 45f
            rivalCars.add(
                PhysicsVehicle(
                    id = "rival_${index + 1}",
                    isPlayer = false,
                    driverName = name,
                    spec = rSpec,
                    primaryColor = rColor,
                    accentColor = Color.White,
                    initialX = offsetPosX,
                    initialY = offsetPosY,
                    initialAngleRad = track.startAngleRad
                )
            )
        }

        _currentScreen.value = ScreenState.IN_RACE
        soundEngine.start()
        startPhysicsLoop()
    }

    private fun startPhysicsLoop() {
        raceLoopJob?.cancel()
        raceLoopJob = viewModelScope.launch(Dispatchers.Default) {
            val track = _selectedTrack.value

            while (true) {
                delay(16) // ~60 FPS tick rate
                val player = playerCar ?: break

                // Update Player Physics
                player.updatePhysics(
                    throttle = inputThrottle,
                    brake = inputBrake,
                    steerInput = inputSteer,
                    nitroTriggered = inputNitro,
                    trackSurfaceGrip = track.gripFactor
                )
                player.checkCheckpoint(track.checkpoints, track.defaultLaps)

                // Sound update
                soundEngine.updateEngineState(player.state.rpm, player.state.isDrifting, player.state.isNitroActive)

                // AI Network Rivals Waypoint Physics Simulation
                rivalCars.forEachIndexed { i, rival ->
                    val targetWP = track.aiWaypoints[rival.state.currentCheckpointIndex % track.aiWaypoints.size]
                    val dx = targetWP.x - rival.state.x
                    val dy = targetWP.y - rival.state.y
                    val targetAngle = kotlin.math.atan2(dy, dx)

                    var angleDiff = targetAngle - rival.state.headingRad
                    while (angleDiff > kotlin.math.PI.toFloat()) angleDiff -= (2 * kotlin.math.PI).toFloat()
                    while (angleDiff < -kotlin.math.PI.toFloat()) angleDiff += (2 * kotlin.math.PI).toFloat()

                    val steer = (angleDiff * 2.0f).coerceIn(-1.0f, 1.0f)
                    val dist = kotlin.math.hypot(dx, dy)

                    if (dist < 120f) {
                        rival.state.currentCheckpointIndex = (rival.state.currentCheckpointIndex + 1) % track.aiWaypoints.size
                    }

                    rival.updatePhysics(
                        throttle = 0.85f + (i * 0.05f),
                        brake = if (kotlin.math.abs(steer) > 0.6f) 0.3f else 0f,
                        steerInput = steer,
                        nitroTriggered = (dist > 300f && Math.random() < 0.02),
                        trackSurfaceGrip = track.gripFactor
                    )
                    rival.checkCheckpoint(track.checkpoints, track.defaultLaps)
                }

                // Calculate Live Positions (P1..P4)
                val allCars = listOf(player) + rivalCars
                val sorted = allCars.sortedWith(
                    compareByDescending<PhysicsVehicle> { it.state.currentLap }
                        .thenByDescending { it.state.currentCheckpointIndex }
                        .thenBy {
                            val cp = track.checkpoints[it.state.currentCheckpointIndex % track.checkpoints.size]
                            kotlin.math.hypot(it.state.x - cp.position.x, it.state.y - cp.position.y)
                        }
                )

                sorted.forEachIndexed { index, car ->
                    car.state.racePosition = index + 1
                }

                _raceTickTrigger.value = System.currentTimeMillis()

                // Check if Player finished race
                if (player.state.raceFinished) {
                    finishRace(player)
                    break
                }
            }
        }
    }

    private fun finishRace(player: PhysicsVehicle) {
        soundEngine.stop()
        val totalTime = System.currentTimeMillis() - player.state.lapStartTimeMillis
        val rank = player.state.racePosition
        val coinsEarned = when (rank) {
            1 -> 2500
            2 -> 1500
            3 -> 800
            else -> 400
        } + (player.state.currentDriftScore / 10)

        val summary = RaceSummaryData(
            rankPosition = rank,
            totalTimeMillis = totalTime,
            bestLapMillis = player.state.bestLapTimeMillis,
            driftScore = player.state.currentDriftScore,
            coinsEarned = coinsEarned,
            isNewRecord = true
        )
        _raceSummary.value = summary

        viewModelScope.launch(Dispatchers.IO) {
            repository.recordRaceResult(
                isWin = rank == 1,
                coinsEarned = coinsEarned,
                driftScore = player.state.currentDriftScore,
                trackId = _selectedTrack.value.id,
                lapTimeMillis = player.state.bestLapTimeMillis,
                vehicleId = player.spec.id,
                vehicleName = player.spec.name
            )
        }

        _currentScreen.value = ScreenState.RACE_SUMMARY
    }

    fun stopRace() {
        raceLoopJob?.cancel()
        soundEngine.stop()
        _currentScreen.value = ScreenState.HOME
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stop()
    }
}
