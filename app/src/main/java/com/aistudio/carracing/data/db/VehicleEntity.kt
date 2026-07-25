package com.aistudio.carracing.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val vehicleId: String,
    val isUnlocked: Boolean,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val rimColorHex: Long,
    val underglowColorHex: Long,
    val isUnderglowEnabled: Boolean,
    val spoilerIndex: Int,
    val engineLevel: Int,
    val handlingLevel: Int,
    val brakeLevel: Int,
    val nitroLevel: Int
)
