package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dungeons")
data class DungeonProgressEntity(
    @PrimaryKey val dungeonId: String,
    val name: String,
    val isDiscovered: Boolean = false,
    val isCleared: Boolean = false,
    val bestClearTimeSec: Int = 0,
    val clearCount: Int = 0
)
