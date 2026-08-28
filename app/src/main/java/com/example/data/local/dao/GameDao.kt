package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.CharacterEntity
import com.example.data.local.entity.DungeonProgressEntity
import com.example.data.local.entity.InventoryEntity
import com.example.data.local.entity.PetEntity
import com.example.data.local.entity.SkillNodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    // Character
    @Query("SELECT * FROM characters WHERE id = 1 LIMIT 1")
    fun getCharacter(): Flow<CharacterEntity?>

    @Query("SELECT * FROM characters WHERE id = 1 LIMIT 1")
    suspend fun getCharacterSync(): CharacterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCharacter(character: CharacterEntity)

    // Pets
    @Query("SELECT * FROM pets ORDER BY id ASC")
    fun getAllPets(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE isActive = 1 LIMIT 1")
    fun getActivePet(): Flow<PetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: PetEntity): Long

    @Update
    suspend fun updatePet(pet: PetEntity)

    @Query("UPDATE pets SET isActive = CASE WHEN id = :petId THEN 1 ELSE 0 END")
    suspend fun setActivePet(petId: Int)

    // Skills
    @Query("SELECT * FROM skills WHERE characterClass = :characterClass")
    fun getSkillsForClass(characterClass: String): Flow<List<SkillNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSkillNode(skillNode: SkillNodeEntity)

    // Dungeons
    @Query("SELECT * FROM dungeons ORDER BY dungeonId ASC")
    fun getAllDungeons(): Flow<List<DungeonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDungeon(dungeon: DungeonProgressEntity)

    // Inventory
    @Query("SELECT * FROM inventory ORDER BY rarity DESC, name ASC")
    fun getAllInventory(): Flow<List<InventoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateItem(item: InventoryEntity)

    @Query("DELETE FROM inventory WHERE itemId = :itemId")
    suspend fun deleteItem(itemId: String)
}
