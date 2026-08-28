package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val characterClass: String, // VANGUARD, MAGE, WARRIOR, ASSASSIN
    val gender: String,         // MALE, FEMALE
    val hairStyle: Int,
    val hairColorHex: String,
    val eyeColorHex: String,
    val outfitStyle: Int,
    val outfitColorHex: String,
    val auraType: String,       // ASTRAL, PYRO, ELECTRO, CRYO, ANEMO
    val title: String,
    val level: Int = 1,
    val currentExp: Int = 0,
    val maxExp: Int = 100,
    val hp: Float = 1200f,
    val maxHp: Float = 1200f,
    val mp: Float = 600f,
    val maxMp: Float = 600f,
    val gold: Int = 2500,
    val skillPoints: Int = 5,
    val classEvolutionStage: Int = 1, // 1: Base, 2: Awakened, 3: Transcendent
    val currentZoneId: String = "verdant_plains",
    val posX: Float = 0f,
    val posZ: Float = 0f,
    val rotationYaw: Float = 0f
)
