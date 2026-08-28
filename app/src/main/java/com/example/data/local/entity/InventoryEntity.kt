package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: String,
    val name: String,
    val description: String,
    val category: String, // POTION, MATERIAL, TAMING, EVOLUTION, WEAPON
    val quantity: Int,
    val rarity: String    // COMMON, RARE, EPIC, MYTHIC
)
