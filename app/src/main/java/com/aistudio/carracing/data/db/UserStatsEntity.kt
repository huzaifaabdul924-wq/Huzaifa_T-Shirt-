package com.aistudio.carracing.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 10000,
    val totalRaces: Int = 0,
    val wins: Int = 0,
    val totalDriftScore: Long = 0L,
    val highestDriftCombo: Int = 0,
    val activeVehicleId: String = "specter_gt"
)
