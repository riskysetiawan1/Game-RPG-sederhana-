package com.example.model

import androidx.compose.ui.graphics.Color

data class PetEvolutionInfo(
    val stage: Int,
    val stageName: String,
    val title: String,
    val description: String,
    val attackBonus: Int,
    val synergySkillName: String,
    val synergySkillDesc: String,
    val color: Color
)

enum class PetSpecies(
    val speciesId: String,
    val baseName: String,
    val element: String,
    val themeColor: Color,
    val description: String,
    val evolutions: List<PetEvolutionInfo>
) {
    STAR_FOX(
        speciesId = "STAR_FOX",
        baseName = "Star Fox",
        element = "Celestial Light",
        themeColor = Color(0xFFFFD54F),
        description = "A sacred spirit fox born from falling meteorites. Grants starlight blessing and fires radiant energy bolts at foes.",
        evolutions = listOf(
            PetEvolutionInfo(
                stage = 1,
                stageName = "Star Fox Kit",
                title = "Curious Astral Kit",
                description = "Playful baby spirit fox with twinkling ears. Fires star orbs at attacking monsters.",
                attackBonus = 40,
                synergySkillName = "Starlight Shower",
                synergySkillDesc = "Fires 10 raining star fragments that bombard the enemy area!",
                color = Color(0xFFFFE082)
            ),
            PetEvolutionInfo(
                stage = 2,
                stageName = "Celestial Kitsune",
                title = "Nine-Tailed Guardian",
                description = "Majestic adult kitsune surrounded by floating spirit wisps. Shields the master and strikes with sacred light.",
                attackBonus = 110,
                synergySkillName = "Foxfire Celestial Storm",
                synergySkillDesc = "Unleashes 9 revolving spirit flames, dealing huge holy damage and blinding targets.",
                color = Color(0xFFFFB300)
            ),
            PetEvolutionInfo(
                stage = 3,
                stageName = "Amaterasu Sovereign",
                title = "Goddess of the Solar Zenith",
                description = "Supreme mythical deity adorned with sun wheels and divine silk ribbons. Dominates the battlefield with astral majesty.",
                attackBonus = 260,
                synergySkillName = "JUDGMENT OF AMATERASU",
                synergySkillDesc = "The heavens open! A golden solar explosion engulfs all mobs for massive catastrophic damage!",
                color = Color(0xFFFF6F00)
            )
        )
    ),
    EMBER_DRAKE(
        speciesId = "EMBER_DRAKE",
        baseName = "Ember Drake",
        element = "Pyro Flame",
        themeColor = Color(0xFFFF5722),
        description = "A fiery dragon whelp found in volcanic caverns. Breathes scorching flames and incinerates enemy armor.",
        evolutions = listOf(
            PetEvolutionInfo(
                stage = 1,
                stageName = "Ember Whelp",
                title = "Flickering Wyrmling",
                description = "Small horned dragon with ruby scales. Hovers around your shoulder spitting embers.",
                attackBonus = 50,
                synergySkillName = "Ignition Breath",
                synergySkillDesc = "Spits a continuous cone of searing flames.",
                color = Color(0xFFFF8A65)
            ),
            PetEvolutionInfo(
                stage = 2,
                stageName = "Inferno Wyvern",
                title = "Molten Skyterror",
                description = "Formidable winged wyvern with razor claws and blazing breath that melts stone.",
                attackBonus = 135,
                synergySkillName = "Hellfire Divebomb",
                synergySkillDesc = "Rushes down from the clouds engulfed in magma, causing an erupting fissure!",
                color = Color(0xFFFF3D00)
            ),
            PetEvolutionInfo(
                stage = 3,
                stageName = "Solar Apocalypse Dragon",
                title = "Titan of the Supernova",
                description = "Mythical draconic overlord crowned with solar flare halos. One roar can awaken volcanoes.",
                attackBonus = 310,
                synergySkillName = "SUPERNOVA EXTINCTION",
                synergySkillDesc = "Charges an apocalyptic solar energy core and annihilates everything in sight!",
                color = Color(0xFFD50000)
            )
        )
    ),
    AQUA_SLIME(
        speciesId = "AQUA_SLIME",
        baseName = "Aqua Slime",
        element = "Cryo / Hydro",
        themeColor = Color(0xFF00B0FF),
        description = "A playful sentient water elemental. Freezes enemies, heals player HP continuously, and summons whirlpools.",
        evolutions = listOf(
            PetEvolutionInfo(
                stage = 1,
                stageName = "Aqua Slime Sprite",
                title = "Bouncy Dewdrop",
                description = "Adorable jelly slime wearing a shell crown. Heals the player for 100 HP every 5 seconds.",
                attackBonus = 35,
                synergySkillName = "Tidal Splash",
                synergySkillDesc = "Bursts into a water geyser, pushing back and slowing mobs.",
                color = Color(0xFF80D8FF)
            ),
            PetEvolutionInfo(
                stage = 2,
                stageName = "Crystal Hydromancer",
                title = "Nymph of the Blue Abyss",
                description = "Graceful elemental nymph floating in a water orb. Casts ice shields and water lances.",
                attackBonus = 95,
                synergySkillName = "Glacial Tsunami",
                synergySkillDesc = "Summons a tidal wave that freezes all enemies solid for 4 seconds!",
                color = Color(0xFF0091EA)
            ),
            PetEvolutionInfo(
                stage = 3,
                stageName = "Tidal Leviathan God",
                title = "Emperor of the Abyssal Depths",
                description = "Legendary sea serpent king crowned in pure sapphire ice. Controls oceans and winter tempests.",
                attackBonus = 240,
                synergySkillName = "MAELSTROM OF THE LEVIATHAN",
                synergySkillDesc = "Draws all enemies into an enormous swirling vortex and crushes them with ice pressure!",
                color = Color(0xFF01579B)
            )
        )
    ),
    SHADOW_PANTHER(
        speciesId = "SHADOW_PANTHER",
        baseName = "Shadow Panther",
        element = "Abyssal Void",
        themeColor = Color(0xFFAA00FF),
        description = "A predator woven from void shadows. Hunts stealthily, pounces from blind spots, and shreds enemy defenses.",
        evolutions = listOf(
            PetEvolutionInfo(
                stage = 1,
                stageName = "Shadow Cub",
                title = "Nocturnal Feline",
                description = "Sleek obsidian kitten with glowing amethyst eyes. Attacks from behind for bonus critical damage.",
                attackBonus = 48,
                synergySkillName = "Phantom Claws",
                synergySkillDesc = "Strikes 3 times in the blink of an eye with shadow claws.",
                color = Color(0xFFE1BEE7)
            ),
            PetEvolutionInfo(
                stage = 2,
                stageName = "Abyssal Stalker",
                title = "Winged Night Stalker",
                description = "Armored panther sprouting smokey dark wings. Grants master 25% critical strike rate.",
                attackBonus = 125,
                synergySkillName = "Eclipse Ambush",
                synergySkillDesc = "Dives from the shadows, delivering an inescapable critical strike execution!",
                color = Color(0xFFBA68C8)
            ),
            PetEvolutionInfo(
                stage = 3,
                stageName = "Eclipse Void Behemoth",
                title = "Sovereign of the Black Hole",
                description = "Mythic predator of the void dimension. Bends reality with dark singularities.",
                attackBonus = 290,
                synergySkillName = "DIMENSIONAL COLLAPSE",
                synergySkillDesc = "Rips a dimensional rift that swallows enemy souls with devastating void damage!",
                color = Color(0xFF4A148C)
            )
        )
    );

    companion object {
        fun fromId(id: String): PetSpecies {
            return entries.find { it.speciesId == id } ?: STAR_FOX
        }
    }
}
