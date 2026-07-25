package com.aistudio.carracing.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.*

data class SkidMark(
    val start: Offset,
    val end: Offset,
    val alpha: Float = 0.8f,
    val color: Color = Color(0xAA111111)
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var color: Color,
    var life: Float = 1.0f, // 1.0 down to 0.0
    var decay: Float = 0.05f
)

data class CarPhysicsState(
    var x: Float,
    var y: Float,
    var headingRad: Float, // Car body rotation in radians
    var speed: Float = 0f, // Current speed magnitude in pixels/tick (~ 0..20 px)
    var vx: Float = 0f,
    var vy: Float = 0f,
    var steeringAngleRad: Float = 0f,
    var rpm: Int = 1000,
    var currentGear: Int = 1,
    var isDrifting: Boolean = false,
    var slipAngleRad: Float = 0f,
    var currentDriftScore: Int = 0,
    var driftComboMultiplier: Float = 1.0f,
    var nitroAmount: Float = 100f, // 0..100
    var isNitroActive: Boolean = false,
    var currentLap: Int = 1,
    var currentCheckpointIndex: Int = 0,
    var lapStartTimeMillis: Long = System.currentTimeMillis(),
    var lastLapTimeMillis: Long = 0L,
    var bestLapTimeMillis: Long = 0L,
    var raceFinished: Boolean = false,
    var racePosition: Int = 1
)

class PhysicsVehicle(
    val id: String,
    val isPlayer: Boolean,
    val driverName: String,
    val spec: VehicleSpec,
    val primaryColor: Color,
    val accentColor: Color,
    val rimColor: Color = Color.LightGray,
    val underglowColor: Color = Color.Transparent,
    val isUnderglowEnabled: Boolean = false,
    val engineLevel: Int = 1,
    val handlingLevel: Int = 1,
    val brakeLevel: Int = 1,
    val nitroLevel: Int = 1,
    initialX: Float,
    initialY: Float,
    initialAngleRad: Float
) {
    val state = CarPhysicsState(x = initialX, y = initialY, headingRad = initialAngleRad)

    // Performance calculations
    val topSpeedLimit: Float = (spec.baseTopSpeedKmh + (engineLevel - 1) * 12f) / 12f // in px/tick
    val accelTorque: Float = (spec.baseAcceleration + (engineLevel - 1) * 0.8f) * 0.08f
    val handlingGrip: Float = (spec.baseHandling + (handlingLevel - 1) * 0.8f) * 0.045f
    val brakeForce: Float = (spec.baseBraking + (brakeLevel - 1) * 0.8f) * 0.12f
    val maxNitroDuration: Float = 100f + (nitroLevel - 1) * 20f

    val skidMarks = mutableListOf<SkidMark>()
    val particles = mutableListOf<Particle>()

    fun updatePhysics(
        throttle: Float, // 0.0 to 1.0
        brake: Float, // 0.0 to 1.0
        steerInput: Float, // -1.0 (left) to +1.0 (right)
        nitroTriggered: Boolean,
        trackSurfaceGrip: Float,
        dt: Float = 1f
    ) {
        if (state.raceFinished) return

        // 1. Steering & Angular Velocity
        val maxSteerAngle = 0.55f * (1f + (handlingLevel - 1) * 0.05f)
        val targetSteerAngle = steerInput * maxSteerAngle
        state.steeringAngleRad = state.steeringAngleRad * 0.7f + targetSteerAngle * 0.3f

        // Steering influence scales with speed
        val speedFactor = (state.speed / topSpeedLimit).coerceIn(0.1f, 1.0f)
        val turnRate = state.steeringAngleRad * handlingGrip * speedFactor * 1.5f
        state.headingRad += turnRate * dt

        // 2. Nitro Boost logic
        if (nitroTriggered && state.nitroAmount > 2f) {
            state.isNitroActive = true
            state.nitroAmount = (state.nitroAmount - 1.2f * dt).coerceAtLeast(0f)
        } else {
            state.isNitroActive = false
            if (state.nitroAmount < maxNitroDuration) {
                state.nitroAmount = (state.nitroAmount + 0.15f * dt).coerceAtMost(maxNitroDuration)
            }
        }

        // 3. Acceleration & Speed
        var currentTorque = throttle * accelTorque
        if (state.isNitroActive) {
            currentTorque *= 2.2f
        }

        val effectiveTopSpeed = if (state.isNitroActive) topSpeedLimit * 1.35f else topSpeedLimit

        if (throttle > 0f) {
            state.speed = (state.speed + currentTorque * dt).coerceAtMost(effectiveTopSpeed)
        } else {
            // Natural drag
            state.speed = (state.speed - 0.03f * dt).coerceAtLeast(0f)
        }

        if (brake > 0f) {
            state.speed = (state.speed - brakeForce * brake * dt).coerceAtLeast(0f)
        }

        // 4. Lateral Physics & Drifting
        // Desired velocity vector based on car heading
        val forwardX = cos(state.headingRad) * state.speed
        val forwardY = sin(state.headingRad) * state.speed

        // Lerp actual velocity towards forward direction based on grip
        val currentGrip = handlingGrip * trackSurfaceGrip
        val lerpFactor = (0.20f * currentGrip).coerceIn(0.05f, 0.5f)

        state.vx = state.vx * (1f - lerpFactor) + forwardX * lerpFactor
        state.vy = state.vy * (1f - lerpFactor) + forwardY * lerpFactor

        // Check slip angle (angle between heading and velocity)
        val velocityHeading = atan2(state.vy, state.vx)
        var angleDiff = abs(state.headingRad - velocityHeading)
        while (angleDiff > PI.toFloat()) angleDiff -= (2 * PI).toFloat()
        angleDiff = abs(angleDiff)

        state.slipAngleRad = angleDiff

        // Drifting condition: significant speed and sideways slip
        val speedKmh = state.speed * 18f
        val slipThreshold = 0.28f / trackSurfaceGrip
        if (speedKmh > 35f && (angleDiff > slipThreshold || (brake > 0.4f && abs(steerInput) > 0.4f))) {
            state.isDrifting = true
            state.driftComboMultiplier = (state.driftComboMultiplier + 0.015f * dt).coerceAtMost(5.0f)
            val addedScore = (speedKmh * sin(angleDiff) * state.driftComboMultiplier * 0.3f).toInt()
            state.currentDriftScore += addedScore

            // Add skid mark
            val oldPos = Offset(state.x, state.y)
            state.x += state.vx * dt
            state.y += state.vy * dt
            val newPos = Offset(state.x, state.y)

            if (skidMarks.size > 200) skidMarks.removeAt(0)
            skidMarks.add(SkidMark(start = oldPos, end = newPos))

            // Add tire smoke particle
            if (particles.size < 60) {
                particles.add(
                    Particle(
                        x = state.x - cos(state.headingRad) * 15f,
                        y = state.y - sin(state.headingRad) * 15f,
                        vx = (Math.random().toFloat() - 0.5f) * 1.5f,
                        vy = (Math.random().toFloat() - 0.5f) * 1.5f,
                        radius = 4f + Math.random().toFloat() * 6f,
                        color = Color(0x99E2E8F0),
                        life = 1.0f,
                        decay = 0.06f
                    )
                )
            }
        } else {
            state.isDrifting = false
            state.driftComboMultiplier = 1.0f
            state.x += state.vx * dt
            state.y += state.vy * dt
        }

        // Add Nitro Particles
        if (state.isNitroActive && particles.size < 80) {
            particles.add(
                Particle(
                    x = state.x - cos(state.headingRad) * 20f,
                    y = state.y - sin(state.headingRad) * 20f,
                    vx = -cos(state.headingRad) * 4f + (Math.random().toFloat() - 0.5f) * 2f,
                    vy = -sin(state.headingRad) * 4f + (Math.random().toFloat() - 0.5f) * 2f,
                    radius = 5f + Math.random().toFloat() * 5f,
                    color = Color(0xFF00E5FF), // Cyan Nitro Flame
                    life = 1.0f,
                    decay = 0.1f
                )
            )
        }

        // Update particles
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx
            p.y += p.vy
            p.life -= p.decay
            if (p.life <= 0f) {
                iterator.remove()
            }
        }

        // 5. Gear & RPM Calculation for Gauge display
        val speedRatio = (state.speed / topSpeedLimit).coerceIn(0f, 1f)
        state.currentGear = (speedRatio * 5).toInt().coerceIn(1, 6)
        val gearSpeedFraction = (speedRatio * 6f) - (state.currentGear - 1)
        state.rpm = (1200 + gearSpeedFraction * 6800).toInt().coerceIn(1000, 8000)
    }

    fun checkCheckpoint(checkpoints: List<TrackCheckpoint>, totalLaps: Int) {
        if (state.raceFinished) return
        val currentCP = checkpoints[state.currentCheckpointIndex]
        val distToCP = hypot(state.x - currentCP.position.x, state.y - currentCP.position.y)

        if (distToCP < currentCP.width) {
            // Next checkpoint reached
            val nextCPIndex = (state.currentCheckpointIndex + 1) % checkpoints.size
            if (nextCPIndex == 0) {
                // Completed a full lap!
                val now = System.currentTimeMillis()
                val lapDuration = now - state.lapStartTimeMillis
                state.lastLapTimeMillis = lapDuration
                if (state.bestLapTimeMillis == 0L || lapDuration < state.bestLapTimeMillis) {
                    state.bestLapTimeMillis = lapDuration
                }

                if (state.currentLap >= totalLaps) {
                    state.raceFinished = true
                } else {
                    state.currentLap += 1
                    state.lapStartTimeMillis = now
                }
            }
            state.currentCheckpointIndex = nextCPIndex
        }
    }
}
