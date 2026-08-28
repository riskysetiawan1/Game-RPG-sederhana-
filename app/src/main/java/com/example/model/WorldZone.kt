package com.example.model

import androidx.compose.ui.graphics.Color

enum class ZoneType(
    val id: String,
    val displayName: String,
    val category: String, // VILLAGE, METROPOLIS, EXP_FARMING, EXTREME, SECRET_DUNGEON
    val description: String,
    val skyColorTop: Color,
    val skyColorBottom: Color,
    val groundColor: Color,
    val ambientMusicTheme: String,
    val minLevelRec: Int,
    val hasSecretDungeon: Boolean,
    val secretDungeonHint: String? = null,
    val isSecretDungeon: Boolean = false,
    val bossName: String? = null
) {
    KOMOREBI_VILLAGE(
        id = "komorebi_village",
        displayName = "Komorebi Blossom Village",
        category = "VILLAGE",
        description = "A peaceful anime village surrounded by blooming sakura cherry blossoms, wooden pagodas, village elder shrines, and crystal springs.",
        skyColorTop = Color(0xFF64B5F6),
        skyColorBottom = Color(0xFFFFCDD2),
        groundColor = Color(0xFF81C784),
        ambientMusicTheme = "Peaceful Flute & Koto",
        minLevelRec = 1,
        hasSecretDungeon = true,
        secretDungeonHint = "Check behind the roaring waterfall at the north village cliffside to uncover the Sunken Crypt!"
    ),
    METROPOLIS(
        id = "neo_astral_metropolis",
        displayName = "Neo-Astral Metropolis",
        category = "METROPOLIS",
        description = "A breathtaking futuristic fantasy capital with soaring crystalline skyscrapers, neon aether energy conduits, and bustling guild plazas.",
        skyColorTop = Color(0xFF1A237E),
        skyColorBottom = Color(0xFF7C4DFF),
        groundColor = Color(0xFF37474F),
        ambientMusicTheme = "Neo-Symphonic Cyber Orchestral",
        minLevelRec = 10,
        hasSecretDungeon = true,
        secretDungeonHint = "Investigate the pulsing purple sewer conduit in Sector 7 undercity to enter the Abyssal Void Core!"
    ),
    VERDANT_PLAINS(
        id = "verdant_plains",
        displayName = "Whispering Verdant Plains",
        category = "EXP_FARMING",
        description = "An enormous open world expanse rolling with green hills, wild anime mobs, ancient stone monoliths, and treasure chests. Ideal for farming massive EXP!",
        skyColorTop = Color(0xFF42A5F5),
        skyColorBottom = Color(0xFFE1F5FE),
        groundColor = Color(0xFF66BB6A),
        ambientMusicTheme = "Expansive Open World Anime Theme",
        minLevelRec = 1,
        hasSecretDungeon = true,
        secretDungeonHint = "A glowing starlight rift in the northern sky leads to the legendary Chrono Spire floating island!"
    ),
    BRIMSTONE_CHASM(
        id = "brimstone_chasm",
        displayName = "Brimstone Volcanic Badlands",
        category = "EXTREME",
        description = "A hostile geothermal landscape crisscrossed by rivers of molten magma, obsidian spires, and fierce fire drakes. High risk, colossal EXP rewards!",
        skyColorTop = Color(0xFF212121),
        skyColorBottom = Color(0xFFFF5722),
        groundColor = Color(0xFF4E342E),
        ambientMusicTheme = "Heavy Orchestral Battle Choirs",
        minLevelRec = 25,
        hasSecretDungeon = false
    ),
    FROSTPEAK_SUMMIT(
        id = "frostpeak_summit",
        displayName = "Frostpeak Celestial Summit",
        category = "EXTREME",
        description = "A freezing alpine summit crowned with shimmering glacial spires, celestial auroras dancing in the polar night, and frost direwolves.",
        skyColorTop = Color(0xFF0D47A1),
        skyColorBottom = Color(0xFF80DEEA),
        groundColor = Color(0xFFECEFF1),
        ambientMusicTheme = "Ethereal Celestial Bell Chimes",
        minLevelRec = 35,
        hasSecretDungeon = false
    ),
    SECRET_DUNGEON_ANCIENT_CRYPT(
        id = "dungeon_ancient_crypt",
        displayName = "Secret: Sunken Crypt of the Ancients",
        category = "SECRET_DUNGEON",
        description = "A forgotten underground labyrinth sealed behind Komorebi's waterfall. Filled with runic sentinels and cursed treasure vaults.",
        skyColorTop = Color(0xFF101820),
        skyColorBottom = Color(0xFF2E7D32),
        groundColor = Color(0xFF263238),
        ambientMusicTheme = "Echoing Dark Cathedral Ambience",
        minLevelRec = 15,
        hasSecretDungeon = false,
        isSecretDungeon = true,
        bossName = "Grave Titan Golem"
    ),
    SECRET_DUNGEON_ABYSSAL_CORE(
        id = "dungeon_abyssal_void",
        displayName = "Secret: Abyssal Void Core",
        category = "SECRET_DUNGEON",
        description = "Hidden in the deep sub-basements of Neo-Metropolis where forbidden dark matter experiments broke dimensional boundaries.",
        skyColorTop = Color(0xFF000000),
        skyColorBottom = Color(0xFF4A148C),
        groundColor = Color(0xFF1A1A24),
        ambientMusicTheme = "Distorted Cosmic Void Pulsing",
        minLevelRec = 30,
        hasSecretDungeon = false,
        isSecretDungeon = true,
        bossName = "Astral Void Harbinger"
    ),
    SECRET_DUNGEON_CHRONO_SPIRE(
        id = "dungeon_chrono_spire",
        displayName = "Secret: Chrono Spire of Eternity",
        category = "SECRET_DUNGEON",
        description = "A mystical sky fortress lost in time, hovering amidst celestial cloud rings. Guarantees Mythic Evolution shards upon conquering.",
        skyColorTop = Color(0xFF311B92),
        skyColorBottom = Color(0xFFFFD54F),
        groundColor = Color(0xFF4527A0),
        ambientMusicTheme = "Grand Temporal Clockwork Symphony",
        minLevelRec = 45,
        hasSecretDungeon = false,
        isSecretDungeon = true,
        bossName = "Chrono Sovereign Aeon"
    );

    companion object {
        fun fromId(id: String): ZoneType {
            return entries.find { it.id == id } ?: VERDANT_PLAINS
        }
    }
}
