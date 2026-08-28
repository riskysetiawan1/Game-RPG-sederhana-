package com.example.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.GameDao
import com.example.data.local.entity.CharacterEntity
import com.example.data.local.entity.DungeonProgressEntity
import com.example.data.local.entity.InventoryEntity
import com.example.data.local.entity.PetEntity
import com.example.data.local.entity.SkillNodeEntity

@Database(
    entities = [
        CharacterEntity::class,
        PetEntity::class,
        SkillNodeEntity::class,
        DungeonProgressEntity::class,
        InventoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZenithDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: ZenithDatabase? = null

        fun getInstance(context: Context): ZenithDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ZenithDatabase::class.java,
                    "zenith_saga_chronicles.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
