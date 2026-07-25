package com.aistudio.carracing.model

import androidx.compose.ui.graphics.Color

data class VehicleSpec(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val baseTopSpeedKmh: Float, // e.g. 210 km/h
    val baseAcceleration: Float, // 0-100 acceleration rating
    val baseHandling: Float, // Grip / Cornering speed
    val baseBraking: Float, // Braking power
    val baseNitroCapacity: Float, // Nitro duration
    val unlockPriceCoins: Int,
    val isDefaultUnlocked: Boolean = false,
    val defaultPrimaryColor: Color,
    val defaultAccentColor: Color
)

object VehiclePresets {
    val ALL_VEHICLES = listOf(
        VehicleSpec(
            id = "nissan_gtr",
            name = "Nissan GT-R Pro-Spec",
            category = "Pro-Spec GT",
            description = "Twin-Turbo VR38DETT with ATTESA E-TS All-Wheel Drive. Legendary apex execution, 820 NM torque, and devastating launch control.",
            baseTopSpeedKmh = 342f,
            baseAcceleration = 9.7f,
            baseHandling = 9.5f,
            baseBraking = 9.1f,
            baseNitroCapacity = 9.0f,
            unlockPriceCoins = 0,
            isDefaultUnlocked = true,
            defaultPrimaryColor = Color(0xFFD0BCFF), // Sophisticated Dark Lavender
            defaultAccentColor = Color(0xFF381E72)   // Deep Purple
        ),
        VehicleSpec(
            id = "specter_gt",
            name = "Specter GT Apex",
            category = "Supercar",
            description = "Balanced twin-turbo V8, ideal for precision cornering and high apex exit speed.",
            baseTopSpeedKmh = 220f,
            baseAcceleration = 8.2f,
            baseHandling = 8.5f,
            baseBraking = 8.0f,
            baseNitroCapacity = 7.5f,
            unlockPriceCoins = 0,
            isDefaultUnlocked = true,
            defaultPrimaryColor = Color(0xFFDC2626), // Crimson
            defaultAccentColor = Color(0xFF00E5FF)  // Cyan
        ),
        VehicleSpec(
            id = "drift_phantom",
            name = "Phantom Drift Spec",
            category = "Drift Tuner",
            description = "High-torque rear-wheel drive built specifically to sustain wide drift angles through hairpins.",
            baseTopSpeedKmh = 205f,
            baseAcceleration = 8.8f,
            baseHandling = 9.4f,
            baseBraking = 7.8f,
            baseNitroCapacity = 8.0f,
            unlockPriceCoins = 3500,
            defaultPrimaryColor = Color(0xFF8B5CF6), // Purple
            defaultAccentColor = Color(0xFFF59E0B)  // Gold
        ),
        VehicleSpec(
            id = "hyperion_v12",
            name = "Hyperion V12",
            category = "Hypercar",
            description = "Aerodynamic carbon monocoque boasting extreme top speed and raw straight-line acceleration.",
            baseTopSpeedKmh = 260f,
            baseAcceleration = 9.5f,
            baseHandling = 7.9f,
            baseBraking = 8.8f,
            baseNitroCapacity = 8.5f,
            unlockPriceCoins = 8500,
            defaultPrimaryColor = Color(0xFF06B6D4), // Cyan
            defaultAccentColor = Color(0xFFEC4899)  // Pink
        ),
        VehicleSpec(
            id = "mud_viper",
            name = "Mud Viper Rally",
            category = "Offroad Beast",
            description = "All-wheel drive rally car engineered for slippery dirt trails and snowy mountain passes.",
            baseTopSpeedKmh = 195f,
            baseAcceleration = 8.6f,
            baseHandling = 9.2f,
            baseBraking = 9.0f,
            baseNitroCapacity = 7.0f,
            unlockPriceCoins = 2500,
            defaultPrimaryColor = Color(0xFF10B981), // Emerald
            defaultAccentColor = Color(0xFFFACC15)  // Yellow
        ),
        VehicleSpec(
            id = "cyber_zero",
            name = "Cyberpunk Zero",
            category = "Proto Prototype",
            description = "Experimental electric hypercar equipped with dual flux turbines and instant nitro regen.",
            baseTopSpeedKmh = 275f,
            baseAcceleration = 9.8f,
            baseHandling = 8.8f,
            baseBraking = 9.2f,
            baseNitroCapacity = 10.0f,
            unlockPriceCoins = 15000,
            defaultPrimaryColor = Color(0xFF111827), // Matte Obsidian
            defaultAccentColor = Color(0xFF22D3EE)  // Electric Cyan
        )
    )

    fun getSpec(id: String): VehicleSpec {
        return ALL_VEHICLES.find { it.id == id } ?: ALL_VEHICLES.first()
    }
}
