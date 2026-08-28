package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.sqrt

enum class MobType(
    val typeId: String,
    val defaultName: String,
    val animeArchetype: String,
    val primaryColor: Color,
    val accentColor: Color,
    val isTameable: Boolean,
    val tameableSpeciesId: String? = null,
    val baseScale: Float = 1.0f,
    val isBoss: Boolean = false
) {
    SLIME_ROYAL(
        typeId = "SLIME_ROYAL",
        defaultName = "Star Slime Sovereign",
        animeArchetype = "Cute bouncy anime crown slime",
        primaryColor = Color(0xFF00E5FF),
        accentColor = Color(0xFFFFD54F),
        isTameable = true,
        tameableSpeciesId = "AQUA_SLIME",
        baseScale = 0.9f
    ),
    CHOCOBIT(
        typeId = "CHOCOBIT",
        defaultName = "Horned Chocobit",
        animeArchetype = "Lively horned running anime bird",
        primaryColor = Color(0xFFFFEE58),
        accentColor = Color(0xFFFF7043),
        isTameable = true,
        tameableSpeciesId = "STAR_FOX",
        baseScale = 1.1f
    ),
    ASTRAL_WOLF(
        typeId = "ASTRAL_WOLF",
        defaultName = "Astral Direwolf",
        animeArchetype = "Mystic runic wolf with glowing fur",
        primaryColor = Color(0xFF7E57C2),
        accentColor = Color(0xFFB388FF),
        isTameable = true,
        tameableSpeciesId = "SHADOW_PANTHER",
        baseScale = 1.3f
    ),
    EMBER_DRAKELING(
        typeId = "EMBER_DRAKELING",
        defaultName = "Wild Volcanic Drakeling",
        animeArchetype = "Horned anime baby dragon",
        primaryColor = Color(0xFFFF5722),
        accentColor = Color(0xFFFFC107),
        isTameable = true,
        tameableSpeciesId = "EMBER_DRAKE",
        baseScale = 1.2f
    ),
    GOBLIN_SKIRMISHER(
        typeId = "GOBLIN_SKIRMISHER",
        defaultName = "Verdant Goblin Marauder",
        animeArchetype = "Comical anime goblin scout with spiked club",
        primaryColor = Color(0xFF66BB6A),
        accentColor = Color(0xFF8D6E63),
        isTameable = false,
        baseScale = 1.0f
    ),
    VOID_SHADOW_KNIGHT(
        typeId = "VOID_SHADOW_KNIGHT",
        defaultName = "Eclipse Void Crusader",
        animeArchetype = "Dark armored ethereal knight with glowing violet visor",
        primaryColor = Color(0xFF311B92),
        accentColor = Color(0xFFEA80FC),
        isTameable = false,
        baseScale = 1.4f
    ),
    BOSS_GRAVE_TITAN(
        typeId = "BOSS_GRAVE_TITAN",
        defaultName = "Grave Titan Golem",
        animeArchetype = "Ancient rune colossus with glowing core",
        primaryColor = Color(0xFF37474F),
        accentColor = Color(0xFF00E676),
        isTameable = false,
        baseScale = 2.8f,
        isBoss = true
    ),
    BOSS_VOID_HARBINGER(
        typeId = "BOSS_VOID_HARBINGER",
        defaultName = "Astral Void Harbinger",
        animeArchetype = "Metropolis dimensional overlord floating with dark matter halo",
        primaryColor = Color(0xFF1A1A2E),
        accentColor = Color(0xFFD500F9),
        isTameable = false,
        baseScale = 3.0f,
        isBoss = true
    ),
    BOSS_CHRONO_AEON(
        typeId = "BOSS_CHRONO_AEON",
        defaultName = "Chrono Sovereign Aeon",
        animeArchetype = "Celestial time deity with floating golden halo gears",
        primaryColor = Color(0xFF4527A0),
        accentColor = Color(0xFFFFD54F),
        isTameable = false,
        baseScale = 3.2f,
        isBoss = true
    )
}

enum class MobState {
    IDLE,
    PATROL,
    CHASE,
    ATTACKING,
    TELEGRAPH_AOE,
    HURT,
    DEAD
}

data class MobInstance(
    val id: String,
    val type: MobType,
    val name: String,
    val level: Int,
    var currentHp: Float,
    val maxHp: Float,
    val attackPower: Float,
    val expYield: Int,
    val goldYield: Int,
    var x: Float,
    var y: Float = 0f,
    var z: Float,
    var state: MobState = MobState.IDLE,
    var stateTimer: Float = 0f,
    var attackCooldown: Float = 0f,
    var dangerRingRadius: Float = 0f, // For telegraphed AoE attacks
    var isEnraged: Boolean = false,
    var hurtAnimationTimer: Float = 0f
) {
    fun distanceTo(px: Float, pz: Float): Float {
        val dx = x - px
        val dz = z - pz
        return sqrt(dx * dx + dz * dz)
    }
}
