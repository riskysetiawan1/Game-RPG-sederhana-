package com.example.model

enum class SkillBranch(val title: String, val subtitle: String) {
    OFFENSE("Path of Destruction", "Empowers offensive combos, elemental burst, and critical lethality"),
    DEFENSE("Path of the Bulwark", "Increases vitality, damage mitigation, and recovery"),
    AWAKENING("Astral Ascension", "Deep class evolution, pet synergy resonance, and ultimate power")
}

data class SkillTreeNode(
    val id: String,
    val classType: ClassType,
    val branch: SkillBranch,
    val name: String,
    val description: String,
    val maxRank: Int = 5,
    val requiredLevel: Int = 1,
    val prerequisiteNodeId: String? = null,
    val iconSymbol: String,
    val statBoostDescription: String
)

object SkillTreeDatabase {
    fun getNodesForClass(classType: ClassType): List<SkillTreeNode> {
        val list = mutableListOf<SkillTreeNode>()

        // Branch 1: OFFENSE
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_off_1",
                classType = classType,
                branch = SkillBranch.OFFENSE,
                name = "Aether Infusion",
                description = "Channels raw celestial energy into weapon strikes, permanently boosting Base Attack.",
                requiredLevel = 1,
                iconSymbol = "⚡",
                statBoostDescription = "+8% Base ATK per rank"
            )
        )
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_off_2",
                classType = classType,
                branch = SkillBranch.OFFENSE,
                name = "Critical Hyper-Drive",
                description = "Refines combat precision to exploit enemy weak points with deadly critical hits.",
                requiredLevel = 5,
                prerequisiteNodeId = "${classType.name.lowercase()}_off_1",
                iconSymbol = "💥",
                statBoostDescription = "+4% Crit Rate, +15% Crit DMG per rank"
            )
        )
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_off_3",
                classType = classType,
                branch = SkillBranch.OFFENSE,
                name = "Elemental Overload",
                description = "Active skills trigger elemental resonance explosions dealing double damage to mobs.",
                requiredLevel = 12,
                prerequisiteNodeId = "${classType.name.lowercase()}_off_2",
                iconSymbol = "🔥",
                statBoostDescription = "+12% Skill Elemental Damage per rank"
            )
        )

        // Branch 2: DEFENSE
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_def_1",
                classType = classType,
                branch = SkillBranch.DEFENSE,
                name = "Astral Ward",
                description = "Creates a passive protective barrier that continuously absorbs incoming damage.",
                requiredLevel = 1,
                iconSymbol = "🛡️",
                statBoostDescription = "+10% Max HP, +5% DEF per rank"
            )
        )
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_def_2",
                classType = classType,
                branch = SkillBranch.DEFENSE,
                name = "Chrono Recovery",
                description = "Accelerates biological repair, recovering HP and MP steadily during active combat.",
                requiredLevel = 7,
                prerequisiteNodeId = "${classType.name.lowercase()}_def_1",
                iconSymbol = "✨",
                statBoostDescription = "+30 HP and +15 MP regeneration/sec per rank"
            )
        )
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_def_3",
                classType = classType,
                branch = SkillBranch.DEFENSE,
                name = "Phantom Reflexes",
                description = "Dodge rolls grant longer invulnerability frames and instant stamina replenishment.",
                requiredLevel = 15,
                prerequisiteNodeId = "${classType.name.lowercase()}_def_2",
                iconSymbol = "💨",
                statBoostDescription = "+0.2s Dodge I-Frame, -10% Skill Cooldown per rank"
            )
        )

        // Branch 3: AWAKENING
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_awk_1",
                classType = classType,
                branch = SkillBranch.AWAKENING,
                name = "Pet Harmony Resonance",
                description = "Links your soul frequency with your active pet, boosting pet combat attack and charging synergy 50% faster.",
                requiredLevel = 8,
                iconSymbol = "🐾",
                statBoostDescription = "+20% Pet ATK, +15% Synergy Charge per rank"
            )
        )
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_awk_2",
                classType = classType,
                branch = SkillBranch.AWAKENING,
                name = "Ascendant Awakening",
                description = "Unlocks Class Evolution Tier! Manifests celestial wings and transforms weapon into divine armament.",
                requiredLevel = 18,
                prerequisiteNodeId = "${classType.name.lowercase()}_awk_1",
                iconSymbol = "👑",
                statBoostDescription = "Unlocks Class Stage 2 & 3 Evolutions, +25% All Stats"
            )
        )
        list.add(
            SkillTreeNode(
                id = "${classType.name.lowercase()}_awk_3",
                classType = classType,
                branch = SkillBranch.AWAKENING,
                name = "ZENITH TRANSCENDENCE",
                description = "The ultimate mastery of the cosmos. Ultimate skills deal catastrophic screen-clearing damage!",
                requiredLevel = 25,
                prerequisiteNodeId = "${classType.name.lowercase()}_awk_2",
                iconSymbol = "🌌",
                statBoostDescription = "+40% Ultimate Burst Damage & Reset cooldown on Boss Break"
            )
        )

        return list
    }
}
