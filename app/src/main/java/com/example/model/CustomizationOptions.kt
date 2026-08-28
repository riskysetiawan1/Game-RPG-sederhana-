package com.example.model

import androidx.compose.ui.graphics.Color

data class CustomizationPalette(
    val id: String,
    val name: String,
    val color: Color,
    val hexString: String
)

object CustomizationOptions {
    val hairStyles = listOf(
        "Spiky Astral Wind",
        "Celestial Twin-Tails",
        "Rebel Wolf Cut",
        "Flowing Silver Fox",
        "Imperial Samurai Bun",
        "Shadow Rogue Fringe"
    )

    val hairColors = listOf(
        CustomizationPalette("hair_cyan", "Starlight Cyan", Color(0xFF00E5FF), "#00E5FF"),
        CustomizationPalette("hair_silver", "Pure Silver", Color(0xFFECEFF1), "#ECEFF1"),
        CustomizationPalette("hair_crimson", "Crimson Ember", Color(0xFFFF1744), "#FF1744"),
        CustomizationPalette("hair_gold", "Solar Blonde", Color(0xFFFFD54F), "#FFD54F"),
        CustomizationPalette("hair_purple", "Void Amethyst", Color(0xFFD500F9), "#D500F9"),
        CustomizationPalette("hair_obsidian", "Midnight Black", Color(0xFF212121), "#212121")
    )

    val eyeColors = listOf(
        CustomizationPalette("eye_azure", "Astral Azure", Color(0xFF2979FF), "#2979FF"),
        CustomizationPalette("eye_ruby", "Ruby Glow", Color(0xFFFF1744), "#FF1744"),
        CustomizationPalette("eye_emerald", "Emerald Spirit", Color(0xFF00E676), "#00E676"),
        CustomizationPalette("eye_amber", "Solar Amber", Color(0xFFFFAB00), "#FFAB00"),
        CustomizationPalette("eye_violet", "Celestial Violet", Color(0xFFAA00FF), "#AA00FF")
    )

    val outfitStyles = listOf(
        "Traveler of the Dawn",
        "Neo-Metropolis Cyber-Kimono",
        "Titan Vanguard Plate",
        "Shadow Cloaked Stalker"
    )

    val outfitColors = listOf(
        CustomizationPalette("outfit_navy", "Cosmic Navy", Color(0xFF1A237E), "#1A237E"),
        CustomizationPalette("outfit_white", "Astral White & Gold", Color(0xFFFAFAFA), "#FAFAFA"),
        CustomizationPalette("outfit_crimson", "Blood Knight Red", Color(0xFFB71C1C), "#B71C1C"),
        CustomizationPalette("outfit_emerald", "Verdant Hunter", Color(0xFF1B5E20), "#1B5E20"),
        CustomizationPalette("outfit_obsidian", "Shadow Stealth", Color(0xFF263238), "#263238")
    )

    val auraTypes = listOf(
        AuraData("ASTRAL", "Astral Celestial", Color(0xFF80D8FF), "Sparkling stars and sacred starlight rings."),
        AuraData("PYRO", "Pyro Inferno", Color(0xFFFF5722), "Blazing flame tongues and fiery embers."),
        AuraData("ELECTRO", "Electro Surge", Color(0xFFE040FB), "Crackling purple lightning sparks."),
        AuraData("CRYO", "Cryo Blizzard", Color(0xFF80DEEA), "Drifting snowflake crystals and frosted sheen."),
        AuraData("ANEMO", "Anemo Vortex", Color(0xFF69F0AE), "Swirling emerald wind ribbons and leaves.")
    )
}

data class AuraData(
    val id: String,
    val name: String,
    val glowColor: Color,
    val description: String
)
