package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val speciesId: String,          // STAR_FOX, EMBER_DRAKE, AQUA_SLIME, SHADOW_PANTHER
    val name: String,
    val level: Int = 1,
    val exp: Int = 0,
    val maxExp: Int = 80,
    val evolutionStage: Int = 1,    // 1: Whelp/Fairy, 2: Mythic Beast, 3: Zenith Sovereign
    val attackPower: Int = 45,
    val loyalty: Int = 100,
    val isActive: Boolean = false
)
