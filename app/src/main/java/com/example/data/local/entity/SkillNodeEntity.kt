package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skills")
data class SkillNodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val characterClass: String,
    val nodeId: String,
    val currentRank: Int = 0
)
