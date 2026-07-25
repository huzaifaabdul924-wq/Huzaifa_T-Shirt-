package com.aistudio.carracing.data.repository

import com.aistudio.carracing.data.db.LapRecordEntity
import com.aistudio.carracing.data.db.RacingDao
import com.aistudio.carracing.data.db.UserStatsEntity
import com.aistudio.carracing.data.db.VehicleEntity
import com.aistudio.carracing.model.VehiclePresets
import com.aistudio.carracing.model.VehicleSpec
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class RacingRepository(private val dao: RacingDao) {

    val userStats: Flow<UserStatsEntity?> = dao.getUserStats()
    val allVehicles: Flow<List<VehicleEntity>> = dao.getAllVehicles()

    suspend fun initializeDefaultsIfEmpty() {
        val currentStats = dao.getUserStats().firstOrNull()
        if (currentStats == null) {
            dao.insertOrUpdateUserStats(
                UserStatsEntity(
                    coins = 12450,
                    totalRaces = 0,
                    wins = 0,
                    totalDriftScore = 0L,
                    highestDriftCombo = 0,
                    activeVehicleId = "nissan_gtr"
                )
            )
        }

        val existingVehicles = dao.getAllVehicles().firstOrNull() ?: emptyList()
        val existingIds = existingVehicles.map { it.vehicleId }.toSet()
        val missingSpecs = VehiclePresets.ALL_VEHICLES.filter { it.id !in existingIds }

        if (missingSpecs.isNotEmpty()) {
            val newEntities = missingSpecs.map { spec ->
                VehicleEntity(
                    vehicleId = spec.id,
                    isUnlocked = spec.isDefaultUnlocked,
                    primaryColorHex = spec.defaultPrimaryColor.toArgb().toLong(),
                    accentColorHex = spec.defaultAccentColor.toArgb().toLong(),
                    rimColorHex = 0xFFCCCCCC,
                    underglowColorHex = 0x00000000,
                    isUnderglowEnabled = false,
                    spoilerIndex = 0,
                    engineLevel = 1,
                    handlingLevel = 1,
                    brakeLevel = 1,
                    nitroLevel = 1
                )
            }
            dao.insertVehicles(newEntities)
        }
    }

    suspend fun setActiveVehicle(vehicleId: String) {
        val stats = dao.getUserStats().firstOrNull() ?: UserStatsEntity()
        dao.insertOrUpdateUserStats(stats.copy(activeVehicleId = vehicleId))
    }

    suspend fun unlockVehicle(spec: VehicleSpec): Boolean {
        val stats = dao.getUserStats().firstOrNull() ?: return false
        if (stats.coins >= spec.unlockPriceCoins) {
            val updatedCoins = stats.coins - spec.unlockPriceCoins
            dao.insertOrUpdateUserStats(stats.copy(coins = updatedCoins))

            val currentVehicle = dao.getVehicleById(spec.id) ?: VehicleEntity(
                vehicleId = spec.id,
                isUnlocked = true,
                primaryColorHex = spec.defaultPrimaryColor.toArgb().toLong(),
                accentColorHex = spec.defaultAccentColor.toArgb().toLong(),
                rimColorHex = 0xFFCCCCCC,
                underglowColorHex = 0x00000000,
                isUnderglowEnabled = false,
                spoilerIndex = 0,
                engineLevel = 1,
                handlingLevel = 1,
                brakeLevel = 1,
                nitroLevel = 1
            )
            dao.insertOrUpdateVehicle(currentVehicle.copy(isUnlocked = true))
            return true
        }
        return false
    }

    suspend fun updateVehicleCustomization(vehicleEntity: VehicleEntity) {
        dao.insertOrUpdateVehicle(vehicleEntity)
    }

    suspend fun upgradeVehiclePart(
        vehicleId: String,
        partType: PartType,
        costCoins: Int
    ): Boolean {
        val stats = dao.getUserStats().firstOrNull() ?: return false
        val vehicle = dao.getVehicleById(vehicleId) ?: return false

        if (stats.coins >= costCoins) {
            dao.insertOrUpdateUserStats(stats.copy(coins = stats.coins - costCoins))

            val updatedVehicle = when (partType) {
                PartType.ENGINE -> vehicle.copy(engineLevel = (vehicle.engineLevel + 1).coerceAtMost(5))
                PartType.HANDLING -> vehicle.copy(handlingLevel = (vehicle.handlingLevel + 1).coerceAtMost(5))
                PartType.BRAKES -> vehicle.copy(brakeLevel = (vehicle.brakeLevel + 1).coerceAtMost(5))
                PartType.NITRO -> vehicle.copy(nitroLevel = (vehicle.nitroLevel + 1).coerceAtMost(5))
            }
            dao.insertOrUpdateVehicle(updatedVehicle)
            return true
        }
        return false
    }

    suspend fun recordRaceResult(
        isWin: Boolean,
        coinsEarned: Int,
        driftScore: Int,
        trackId: String,
        lapTimeMillis: Long,
        vehicleId: String,
        vehicleName: String
    ) {
        val stats = dao.getUserStats().firstOrNull() ?: UserStatsEntity()
        dao.insertOrUpdateUserStats(
            stats.copy(
                coins = stats.coins + coinsEarned,
                totalRaces = stats.totalRaces + 1,
                wins = if (isWin) stats.wins + 1 else stats.wins,
                totalDriftScore = stats.totalDriftScore + driftScore
            )
        )

        if (lapTimeMillis > 0L) {
            dao.insertLapRecord(
                LapRecordEntity(
                    trackId = trackId,
                    bestLapTimeMillis = lapTimeMillis,
                    vehicleId = vehicleId,
                    vehicleName = vehicleName
                )
            )
        }
    }

    fun getLapRecords(trackId: String): Flow<List<LapRecordEntity>> {
        return dao.getTopRecordsForTrack(trackId)
    }
}

enum class PartType {
    ENGINE,
    HANDLING,
    BRAKES,
    NITRO
}
