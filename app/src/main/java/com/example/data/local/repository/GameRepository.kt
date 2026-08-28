package com.example.data.local.repository

import com.example.data.local.dao.GameDao
import com.example.data.local.entity.CharacterEntity
import com.example.data.local.entity.DungeonProgressEntity
import com.example.data.local.entity.InventoryEntity
import com.example.data.local.entity.PetEntity
import com.example.data.local.entity.SkillNodeEntity
import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameDao: GameDao) {

    val character: Flow<CharacterEntity?> = gameDao.getCharacter()
    val allPets: Flow<List<PetEntity>> = gameDao.getAllPets()
    val activePet: Flow<PetEntity?> = gameDao.getActivePet()
    val allDungeons: Flow<List<DungeonProgressEntity>> = gameDao.getAllDungeons()
    val allInventory: Flow<List<InventoryEntity>> = gameDao.getAllInventory()

    suspend fun getCharacterSync(): CharacterEntity? = gameDao.getCharacterSync()

    suspend fun saveCharacter(character: CharacterEntity) {
        gameDao.saveCharacter(character)
    }

    suspend fun insertPet(pet: PetEntity): Long = gameDao.insertPet(pet)

    suspend fun updatePet(pet: PetEntity) {
        gameDao.updatePet(pet)
    }

    suspend fun setActivePet(petId: Int) {
        gameDao.setActivePet(petId)
    }

    fun getSkillsForClass(characterClass: String): Flow<List<SkillNodeEntity>> {
        return gameDao.getSkillsForClass(characterClass)
    }

    suspend fun saveSkillNode(skillNode: SkillNodeEntity) {
        gameDao.saveSkillNode(skillNode)
    }

    suspend fun saveDungeon(dungeon: DungeonProgressEntity) {
        gameDao.saveDungeon(dungeon)
    }

    suspend fun insertOrUpdateItem(item: InventoryEntity) {
        gameDao.insertOrUpdateItem(item)
    }

    suspend fun seedInitialDataIfEmpty() {
        val current = gameDao.getCharacterSync()
        if (current == null) {
            // Seed default inventory
            gameDao.insertOrUpdateItem(
                InventoryEntity(
                    itemId = "item_potion_hp",
                    name = "Celestial Nectar (HP)",
                    description = "Restores 500 HP instantly.",
                    category = "POTION",
                    quantity = 10,
                    rarity = "COMMON"
                )
            )
            gameDao.insertOrUpdateItem(
                InventoryEntity(
                    itemId = "item_potion_mp",
                    name = "Astral Ether (MP)",
                    description = "Restores 300 MP for elemental skills.",
                    category = "POTION",
                    quantity = 10,
                    rarity = "COMMON"
                )
            )
            gameDao.insertOrUpdateItem(
                InventoryEntity(
                    itemId = "item_taming_orb",
                    name = "Astral Taming Orb",
                    description = "Used to tame wild anime beasts in the open world.",
                    category = "TAMING",
                    quantity = 5,
                    rarity = "RARE"
                )
            )
            gameDao.insertOrUpdateItem(
                InventoryEntity(
                    itemId = "item_evo_crystal",
                    name = "Zenith Evolution Shard",
                    description = "Priceless shard that catalyzes pet and class evolution.",
                    category = "EVOLUTION",
                    quantity = 3,
                    rarity = "EPIC"
                )
            )

            // Seed Secret Dungeons
            gameDao.saveDungeon(
                DungeonProgressEntity(
                    dungeonId = "dungeon_ancient_crypt",
                    name = "Sunken Crypt of the Ancients",
                    isDiscovered = true,
                    isCleared = false
                )
            )
            gameDao.saveDungeon(
                DungeonProgressEntity(
                    dungeonId = "dungeon_abyssal_void",
                    name = "Abyssal Void Core (Metropolis)",
                    isDiscovered = false,
                    isCleared = false
                )
            )
            gameDao.saveDungeon(
                DungeonProgressEntity(
                    dungeonId = "dungeon_chrono_spire",
                    name = "Chrono Spire of Eternity",
                    isDiscovered = false,
                    isCleared = false
                )
            )

            // Seed starter pet
            val starterPetId = gameDao.insertPet(
                PetEntity(
                    speciesId = "STAR_FOX",
                    name = "Kira (Star Fox)",
                    level = 1,
                    exp = 0,
                    maxExp = 100,
                    evolutionStage = 1,
                    attackPower = 55,
                    loyalty = 100,
                    isActive = true
                )
            )
        }
    }
}
