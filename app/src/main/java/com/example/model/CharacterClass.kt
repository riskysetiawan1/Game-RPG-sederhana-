package com.example.model

enum class ClassType(
    val displayName: String,
    val title: String,
    val description: String,
    val primaryWeapon: String,
    val elementalAffinity: String,
    val baseHp: Float,
    val baseMp: Float,
    val baseAtk: Float,
    val baseDef: Float,
    val baseCrit: Float
) {
    VANGUARD(
        displayName = "Zenith Vanguard",
        title = "The Astral Swordmaster",
        description = "A versatile master of the celestial blade. Unleashes balanced close-quarters slashes and radiant energy shockwaves.",
        primaryWeapon = "Astral Katana",
        elementalAffinity = "Celestial Light",
        baseHp = 1400f,
        baseMp = 600f,
        baseAtk = 180f,
        baseDef = 120f,
        baseCrit = 15f
    ),
    MAGE(
        displayName = "Arcane Weaver",
        title = "Sorceress of the Heavens",
        description = "Commands the raw primal elements. Destroys legions from afar with catastrophic elemental explosions and temporal magic.",
        primaryWeapon = "Astral Grimoire & Orb",
        elementalAffinity = "Arcane Fire & Frost",
        baseHp = 950f,
        baseMp = 1200f,
        baseAtk = 240f,
        baseDef = 70f,
        baseCrit = 20f
    ),
    WARRIOR(
        displayName = "Iron Juggernaut",
        title = "Shield of the Realm",
        description = "An immovable bastion with heavy armor and greatsword. Crushes enemy ranks with devastating earth-shattering blows.",
        primaryWeapon = "Titan Greatsword",
        elementalAffinity = "Earth & Thunder",
        baseHp = 2200f,
        baseMp = 400f,
        baseAtk = 160f,
        baseDef = 200f,
        baseCrit = 10f
    ),
    ASSASSIN(
        displayName = "Shadow Phantom",
        title = "Ghost of the Eclipse",
        description = "Swift and lethal, striking from dimensional rifts. High critical burst damage and elusive shadow step maneuvers.",
        primaryWeapon = "Dual Eclipse Daggers",
        elementalAffinity = "Shadow & Electro",
        baseHp = 1050f,
        baseMp = 700f,
        baseAtk = 260f,
        baseDef = 85f,
        baseCrit = 35f
    );

    fun getEvolutionTitle(stage: Int): String {
        return when (this) {
            VANGUARD -> when (stage) {
                1 -> "Zenith Vanguard"
                2 -> "Astral Blade Sovereign"
                else -> "Celestial Demigod"
            }
            MAGE -> when (stage) {
                1 -> "Arcane Weaver"
                2 -> "Archmage of the Eclipse"
                else -> "Primordial Luminary"
            }
            WARRIOR -> when (stage) {
                1 -> "Iron Juggernaut"
                2 -> "Berserker Titan"
                else -> "Colossus of Ruin"
            }
            ASSASSIN -> when (stage) {
                1 -> "Shadow Phantom"
                2 -> "Abyssal Reaper"
                else -> "Phantom Void God"
            }
        }
    }

    fun getSkills(): List<CombatSkill> {
        return when (this) {
            VANGUARD -> listOf(
                CombatSkill(
                    id = "vanguard_skill_1",
                    name = "Astral Slash",
                    description = "Fires a razor-sharp arc of celestial starlight forward.",
                    mpCost = 45f,
                    cooldownSec = 4f,
                    damageMultiplier = 2.2f,
                    effectType = "LIGHT_ARC"
                ),
                CombatSkill(
                    id = "vanguard_skill_2",
                    name = "Zenith Cross",
                    description = "Dashes through enemies and unleashes an X-shaped cross explosion.",
                    mpCost = 70f,
                    cooldownSec = 8f,
                    damageMultiplier = 3.5f,
                    effectType = "CROSS_BURST"
                ),
                CombatSkill(
                    id = "vanguard_skill_3",
                    name = "Heavenly Aegis",
                    description = "Surrounds player with rotating light blades, increasing ATK and DEF by 30%.",
                    mpCost = 60f,
                    cooldownSec = 14f,
                    damageMultiplier = 1.5f,
                    effectType = "BUFF_BLADES"
                ),
                CombatSkill(
                    id = "vanguard_ult",
                    name = "SUPERNOVA ZENITH",
                    description = "Summons colossal descending anime astral swords, devastating the entire battlefield!",
                    mpCost = 150f,
                    cooldownSec = 25f,
                    damageMultiplier = 8.0f,
                    effectType = "ULTIMATE_BURST",
                    isUltimate = true
                )
            )
            MAGE -> listOf(
                CombatSkill(
                    id = "mage_skill_1",
                    name = "Solar Flare Orb",
                    description = "Hurls a homing fireball that detonates into a fiery vortex.",
                    mpCost = 50f,
                    cooldownSec = 3.5f,
                    damageMultiplier = 2.4f,
                    effectType = "FIREBALL"
                ),
                CombatSkill(
                    id = "mage_skill_2",
                    name = "Glacial Nova",
                    description = "Freezes the ground in front, impaling enemies with icy stalagmites.",
                    mpCost = 75f,
                    cooldownSec = 7f,
                    damageMultiplier = 3.2f,
                    effectType = "ICE_SPIKES"
                ),
                CombatSkill(
                    id = "mage_skill_3",
                    name = "Thunder Tempest",
                    description = "Calls down consecutive lightning strikes around the player.",
                    mpCost = 90f,
                    cooldownSec = 11f,
                    damageMultiplier = 4.0f,
                    effectType = "LIGHTNING_STRIKE"
                ),
                CombatSkill(
                    id = "mage_ult",
                    name = "ASTRONOMIC METEOR",
                    description = "Rips open the sky, crashing an enormous glowing star down on all foes!",
                    mpCost = 180f,
                    cooldownSec = 26f,
                    damageMultiplier = 9.5f,
                    effectType = "ULTIMATE_METEOR",
                    isUltimate = true
                )
            )
            WARRIOR -> listOf(
                CombatSkill(
                    id = "warrior_skill_1",
                    name = "Ground Breaker",
                    description = "Slams the greatsword down, shattering the ground in a shockwave.",
                    mpCost = 35f,
                    cooldownSec = 4f,
                    damageMultiplier = 2.0f,
                    effectType = "SHOCKWAVE"
                ),
                CombatSkill(
                    id = "warrior_skill_2",
                    name = "Cyclone Cleave",
                    description = "Rapidly spins with the greatsword, pulling in and slicing all nearby mobs.",
                    mpCost = 60f,
                    cooldownSec = 8f,
                    damageMultiplier = 3.6f,
                    effectType = "SPIN_SLASH"
                ),
                CombatSkill(
                    id = "warrior_skill_3",
                    name = "Unstoppable Roar",
                    description = "Enters berserk state, healing 25% HP and granting super armor.",
                    mpCost = 50f,
                    cooldownSec = 15f,
                    damageMultiplier = 1.2f,
                    effectType = "BERSERK_BUFF"
                ),
                CombatSkill(
                    id = "warrior_ult",
                    name = "TITAN RAGNAROK",
                    description = "Leaps high into the sky and crashes down like an apocalyptic asteroid!",
                    mpCost = 120f,
                    cooldownSec = 24f,
                    damageMultiplier = 8.5f,
                    effectType = "TITAN_CRASH",
                    isUltimate = true
                )
            )
            ASSASSIN -> listOf(
                CombatSkill(
                    id = "assassin_skill_1",
                    name = "Shadow Shuriken Flurry",
                    description = "Throws 5 energized shurikens that pierce and bleed targets.",
                    mpCost = 40f,
                    cooldownSec = 3f,
                    damageMultiplier = 2.3f,
                    effectType = "SHURIKEN"
                ),
                CombatSkill(
                    id = "assassin_skill_2",
                    name = "Abyssal Step",
                    description = "Instantly blinks behind the nearest mob and strikes with 100% crit chance.",
                    mpCost = 65f,
                    cooldownSec = 6f,
                    damageMultiplier = 4.2f,
                    effectType = "BLINK_BACKSTAB"
                ),
                CombatSkill(
                    id = "assassin_skill_3",
                    name = "Smoke Veil",
                    description = "Becomes invisible and immune for 3s, boosting movement speed by 50%.",
                    mpCost = 55f,
                    cooldownSec = 12f,
                    damageMultiplier = 1.0f,
                    effectType = "STEALTH"
                ),
                CombatSkill(
                    id = "assassin_ult",
                    name = "OMNISLASH ECLIPSE",
                    description = "Vanishes into pure darkness, executing 12 lightning-speed slashes across the screen!",
                    mpCost = 140f,
                    cooldownSec = 22f,
                    damageMultiplier = 10.0f,
                    effectType = "OMNISLASH",
                    isUltimate = true
                )
            )
        }
    }
}

data class CombatSkill(
    val id: String,
    val name: String,
    val description: String,
    val mpCost: Float,
    val cooldownSec: Float,
    val damageMultiplier: Float,
    val effectType: String,
    val isUltimate: Boolean = false
)
