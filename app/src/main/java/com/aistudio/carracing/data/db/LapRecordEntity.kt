package com.aistudio.carracing.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lap_records")
data class LapRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val bestLapTimeMillis: Long,
    val vehicleId: String,
    val vehicleName: String,
    val timestamp: Long = System.currentTimeMillis()
)
