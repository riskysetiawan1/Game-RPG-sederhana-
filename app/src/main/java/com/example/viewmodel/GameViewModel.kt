package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.database.ZenithDatabase
import com.example.data.local.entity.CharacterEntity
import com.example.data.local.entity.DungeonProgressEntity
import com.example.data.local.entity.InventoryEntity
import com.example.data.local.entity.PetEntity
import com.example.data.local.entity.SkillNodeEntity
import com.example.data.local.repository.GameRepository
import com.example.model.Camera3D
import com.example.model.ClassType
import com.example.model.CombatSkill
import com.example.model.FloatingDamageNumber
import com.example.model.MobInstance
import com.example.model.MobState
import com.example.model.MobType
import com.example.model.Particle3D
import com.example.model.PetSpecies
import com.example.model.SkillTreeDatabase
import com.example.model.StructureType
import com.example.model.WorldStructure
import com.example.model.ZoneType
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class GameUiState(
    val character: CharacterEntity? = null,
    val selectedClass: ClassType = ClassType.VANGUARD,
    val currentZone: ZoneType = ZoneType.VERDANT_PLAINS,
    val activePet: PetEntity? = null,
    val allPets: List<PetEntity> = emptyList(),
    val inventory: List<InventoryEntity> = emptyList(),
    val dungeons: List<DungeonProgressEntity> = emptyList(),
    val unlockedSkills: List<SkillNodeEntity> = emptyList(),
    // Combat state
    val skillCooldowns: Map<String, Float> = emptyMap(),
    val petSynergyGauge: Float = 45f, // 0 to 100%
    val comboCount: Int = 0,
    val comboTimer: Float = 0f,
    val attackAnimationProgress: Float = 0f,
    val isDashing: Boolean = false,
    val dashCooldown: Float = 0f,
    val ultimateCutInVisible: Boolean = false,
    val ultimateName: String = "",
    // Taming
    val nearestTameableMob: MobInstance? = null,
    val tamingSuccessMessage: String? = null,
    // Secret Dungeon prompt
    val nearDungeonPortal: WorldStructure? = null,
    // Notification & Chat
    val worldChatMessages: List<String> = emptyList(),
    val bannerNotification: String? = null,
    // Dialog overlays
    val showSkillTree: Boolean = false,
    val showPetSanctuary: Boolean = false,
    val showWorldMap: Boolean = false,
    val showInventory: Boolean = false,
    val showDungeonModal: Boolean = false,
    val showCharacterCreator: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    // 3D Engine State
    val camera = Camera3D(x = 0f, y = 1.6f, z = 0f, yawDeg = 0f, pitchDeg = 0f)
    val structures = mutableListOf<WorldStructure>()
    val mobs = mutableListOf<MobInstance>()
    val floatingDamages = mutableListOf<FloatingDamageNumber>()
    val particles = mutableListOf<Particle3D>()

    // Movement control vectors
    private var moveForward = 0f
    private var moveStrafe = 0f

    init {
        val db = ZenithDatabase.getInstance(application)
        repository = GameRepository(db.gameDao())

        // Initial setup
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()

            // Observe Database
            launch {
                repository.character.collect { char ->
                    if (char == null) {
                        _uiState.update { it.copy(showCharacterCreator = true) }
                    } else {
                        val cls = try { ClassType.valueOf(char.characterClass) } catch (e: Exception) { ClassType.VANGUARD }
                        val zone = ZoneType.fromId(char.currentZoneId)
                        camera.x = char.posX
                        camera.z = char.posZ
                        camera.yawDeg = char.rotationYaw
                        _uiState.update {
                            it.copy(
                                character = char,
                                selectedClass = cls,
                                currentZone = zone,
                                showCharacterCreator = false
                            )
                        }
                        loadZoneEnvironment(zone)
                    }
                }
            }

            launch {
                repository.allPets.collect { pets ->
                    val active = pets.find { it.isActive }
                    _uiState.update { it.copy(allPets = pets, activePet = active) }
                }
            }

            launch {
                repository.allInventory.collect { items ->
                    _uiState.update { it.copy(inventory = items) }
                }
            }

            launch {
                repository.allDungeons.collect { dungeons ->
                    _uiState.update { it.copy(dungeons = dungeons) }
                }
            }

            launch {
                val currentClass = _uiState.value.selectedClass.name
                repository.getSkillsForClass(currentClass).collect { skills ->
                    _uiState.update { it.copy(unlockedSkills = skills) }
                }
            }
        }

        // Start Simulated World Chat & Server Announcements
        initWorldChat()

        // Start 60fps Game Loop
        startGameLoop()
    }

    private fun initWorldChat() {
        val sampleChats = listOf(
            "[World] Sakura_Blade: Anyone want to party up for the Sunken Crypt secret boss?",
            "[Guild] Astral_Zenith: Welcome new adventurers to Zenith Saga!",
            "[Notice] Server: Special EXP Boost active in Whispering Verdant Plains!",
            "[World] CloudStrife: Just evolved my Star Fox into Celestial Kitsune! Visuals are incredible!",
            "[Trade] Merchant_Lin: Buying Evolution Shards for 5,000 Gold in Neo-Metropolis!",
            "[World] VoidWalker: Watch out for the Grave Titan's red AoE slam, gotta dodge roll!"
        )
        _uiState.update { it.copy(worldChatMessages = sampleChats) }

        viewModelScope.launch {
            while (isActive) {
                delay(12000)
                val randomMessage = sampleChats.random()
                _uiState.update {
                    val list = it.worldChatMessages.toMutableList()
                    if (list.size >= 8) list.removeAt(0)
                    list.add(randomMessage)
                    it.copy(worldChatMessages = list)
                }
            }
        }
    }

    // ---------------- Environment & Mob Spawning ----------------
    fun loadZoneEnvironment(zone: ZoneType) {
        structures.clear()
        mobs.clear()
        floatingDamages.clear()
        particles.clear()

        when (zone) {
            ZoneType.KOMOREBI_VILLAGE -> {
                // Pagodas, Torii Gates, Sakura Trees, Waypoint
                structures.add(WorldStructure("shrine_1", StructureType.PAGODA_SHRINE, "Komorebi Grand Pagoda", 0f, 0f, 25f, 1.4f))
                structures.add(WorldStructure("torii_1", StructureType.TORII_GATE, "Sacred Torii Gate", 0f, 0f, 10f, 1.1f))
                structures.add(WorldStructure("waypoint_1", StructureType.WAYPOINT_CRYSTAL, "Village Teleport Waypoint", 8f, 0f, 8f, 1.0f))

                for (i in -4..4 step 2) {
                    structures.add(WorldStructure("tree_$i", StructureType.SAKURA_TREE, "Sakura Blossom", i * 6f, 0f, 18f + (i % 3) * 4f, 1.2f))
                }

                // Secret Dungeon Entrance behind village waterfall
                structures.add(
                    WorldStructure(
                        id = "portal_crypt",
                        type = StructureType.SECRET_DUNGEON_PORTAL,
                        name = "Secret: Sunken Crypt Entrance",
                        x = -22f,
                        y = 0f,
                        z = 32f,
                        scale = 1.3f,
                        interactPrompt = "Enter Sunken Crypt (Secret Dungeon)"
                    )
                )

                // Training Dummies & Peaceful Slimes
                mobs.add(MobInstance("dummy_1", MobType.SLIME_ROYAL, "Training Slime", 1, 800f, 800f, 10f, 35, 20, 6f, 0f, 16f))
                mobs.add(MobInstance("chocobit_1", MobType.CHOCOBIT, "Village Chocobit", 2, 950f, 950f, 15f, 45, 30, -8f, 0f, 14f))
            }

            ZoneType.METROPOLIS -> {
                // High-tech Neo Skyscraper skyline, holographic conduits
                for (x in listOf(-30f, -15f, 15f, 30f)) {
                    for (z in listOf(20f, 45f)) {
                        structures.add(WorldStructure("bldg_${x}_$z", StructureType.METROPOLIS_SKYSCRAPER, "Astral Tower", x, 0f, z, 1.3f))
                    }
                }
                structures.add(WorldStructure("waypoint_metro", StructureType.WAYPOINT_CRYSTAL, "Central Metropolis Plaza", 0f, 0f, 8f, 1.2f))

                // Secret Dungeon Portal to Void Core
                structures.add(
                    WorldStructure(
                        id = "portal_void",
                        type = StructureType.SECRET_DUNGEON_PORTAL,
                        name = "Secret: Abyssal Void Core",
                        x = 0f,
                        y = 0f,
                        z = 52f,
                        scale = 1.5f,
                        interactPrompt = "Enter Abyssal Void Core (Secret Dungeon)"
                    )
                )

                // High-tech anime mobs
                mobs.add(MobInstance("wolf_metro", MobType.ASTRAL_WOLF, "Cyber Astral Wolf", 14, 2800f, 2800f, 65f, 180, 140, 10f, 0f, 25f))
                mobs.add(MobInstance("knight_metro", MobType.VOID_SHADOW_KNIGHT, "Void Crusader", 16, 3600f, 3600f, 80f, 240, 200, -12f, 0f, 30f))
            }

            ZoneType.VERDANT_PLAINS -> {
                // Vast open fields for EXP farming!
                structures.add(WorldStructure("waypoint_plains", StructureType.WAYPOINT_CRYSTAL, "Verdant Plains Crossroads", 0f, 0f, 6f, 1.1f))
                structures.add(WorldStructure("monolith_1", StructureType.ANCIENT_MONOLITH, "Ancient Rune Pillar", -18f, 0f, 22f, 1.2f))
                structures.add(WorldStructure("monolith_2", StructureType.ANCIENT_MONOLITH, "Ancient Rune Pillar", 18f, 0f, 22f, 1.2f))

                // Floating Secret Dungeon Chrono Portal
                structures.add(
                    WorldStructure(
                        id = "portal_chrono",
                        type = StructureType.SECRET_DUNGEON_PORTAL,
                        name = "Secret: Chrono Spire Rift",
                        x = 0f,
                        y = 0f,
                        z = 48f,
                        scale = 1.6f,
                        interactPrompt = "Ascend to Chrono Spire of Eternity"
                    )
                )

                // Numerous anime mobs roaming for farming EXP!
                val mobTemplates = listOf(
                    Triple(MobType.SLIME_ROYAL, "Star Slime Sovereign", 4),
                    Triple(MobType.CHOCOBIT, "Horned Chocobit", 5),
                    Triple(MobType.ASTRAL_WOLF, "Astral Direwolf", 7),
                    Triple(MobType.GOBLIN_SKIRMISHER, "Verdant Goblin Marauder", 6),
                    Triple(MobType.EMBER_DRAKELING, "Wild Drakeling", 8)
                )

                for (i in 0..8) {
                    val template = mobTemplates[i % mobTemplates.size]
                    val angle = (i.toFloat() / 9f) * 2f * Math.PI
                    val dist = 14f + (i * 3.5f)
                    val mx = (cos(angle) * dist).toFloat()
                    val mz = (sin(angle) * dist).toFloat() + 15f
                    val hp = 1000f + (template.third * 180f)
                    mobs.add(
                        MobInstance(
                            id = "plains_mob_$i",
                            type = template.first,
                            name = template.second,
                            level = template.third,
                            currentHp = hp,
                            maxHp = hp,
                            attackPower = 20f + (template.third * 5f),
                            expYield = 70 + (template.third * 25),
                            goldYield = 40 + (template.third * 15),
                            x = mx,
                            z = mz
                        )
                    )
                }
            }

            ZoneType.BRIMSTONE_CHASM -> {
                structures.add(WorldStructure("waypoint_badlands", StructureType.WAYPOINT_CRYSTAL, "Brimstone Ridge Waypoint", 0f, 0f, 8f))
                mobs.add(MobInstance("drake_1", MobType.EMBER_DRAKELING, "Volcanic Pyro Drake", 26, 6200f, 6200f, 130f, 450, 320, 8f, 0f, 20f))
                mobs.add(MobInstance("drake_2", MobType.EMBER_DRAKELING, "Ancient Ash Dragon", 28, 7500f, 7500f, 160f, 580, 420, -10f, 0f, 24f))
            }

            ZoneType.FROSTPEAK_SUMMIT -> {
                structures.add(WorldStructure("waypoint_frost", StructureType.WAYPOINT_CRYSTAL, "Frostpeak Summit Pillar", 0f, 0f, 8f))
                mobs.add(MobInstance("frost_wolf_1", MobType.ASTRAL_WOLF, "Glacial Blizzard Wolf", 36, 9200f, 9200f, 190f, 850, 600, 12f, 0f, 22f))
            }

            ZoneType.SECRET_DUNGEON_ANCIENT_CRYPT -> {
                // Secret Dungeon #1: Ancient Crypt Boss
                structures.add(WorldStructure("boss_altar", StructureType.ANCIENT_MONOLITH, "Ancient Seal Altar", 0f, 0f, 28f, 1.8f))
                mobs.add(
                    MobInstance(
                        id = "boss_grave_titan",
                        type = MobType.BOSS_GRAVE_TITAN,
                        name = "Grave Titan Golem",
                        level = 20,
                        currentHp = 22000f,
                        maxHp = 22000f,
                        attackPower = 180f,
                        expYield = 3500,
                        goldYield = 2800,
                        x = 0f,
                        z = 24f
                    )
                )
            }

            ZoneType.SECRET_DUNGEON_ABYSSAL_CORE -> {
                // Secret Dungeon #2: Void Harbinger Boss
                structures.add(WorldStructure("core_portal", StructureType.SECRET_DUNGEON_PORTAL, "Dark Matter Singularity", 0f, 0f, 32f, 2.0f))
                mobs.add(
                    MobInstance(
                        id = "boss_void_lord",
                        type = MobType.BOSS_VOID_HARBINGER,
                        name = "Astral Void Harbinger",
                        level = 32,
                        currentHp = 42000f,
                        maxHp = 42000f,
                        attackPower = 260f,
                        expYield = 6500,
                        goldYield = 5000,
                        x = 0f,
                        z = 28f
                    )
                )
            }

            ZoneType.SECRET_DUNGEON_CHRONO_SPIRE -> {
                // Secret Dungeon #3: Chrono Sovereign Boss
                structures.add(WorldStructure("chrono_altar", StructureType.WAYPOINT_CRYSTAL, "Chronos Wheel", 0f, 0f, 30f, 2.2f))
                mobs.add(
                    MobInstance(
                        id = "boss_chrono_aeon",
                        type = MobType.BOSS_CHRONO_AEON,
                        name = "Chrono Sovereign Aeon",
                        level = 50,
                        currentHp = 80000f,
                        maxHp = 80000f,
                        attackPower = 380f,
                        expYield = 15000,
                        goldYield = 12000,
                        x = 0f,
                        z = 26f
                    )
                )
            }
        }
    }

    // ---------------- Real-Time Game Loop (60 FPS) ----------------
    private fun startGameLoop() {
        viewModelScope.launch {
            var lastTime = System.currentTimeMillis()
            var petAttackTimer = 0f

            while (isActive) {
                val now = System.currentTimeMillis()
                val dt = ((now - lastTime) / 1000f).coerceIn(0.005f, 0.05f)
                lastTime = now

                // 1. Player Movement & Physics
                val speed = if (_uiState.value.isDashing) 18f else 7.5f
                val yawRad = Math.toRadians(camera.yawDeg.toDouble()).toFloat()
                val forwardX = sin(yawRad)
                val forwardZ = cos(yawRad)
                val strafeX = cos(yawRad)
                val strafeZ = -sin(yawRad)

                camera.x += (forwardX * moveForward + strafeX * moveStrafe) * speed * dt
                camera.z += (forwardZ * moveForward + strafeZ * moveStrafe) * speed * dt

                // 2. Cooldown Updates & Timers
                _uiState.update { current ->
                    val updatedCd = current.skillCooldowns.mapValues { (_, cd) ->
                        (cd - dt).coerceAtLeast(0f)
                    }.filterValues { it > 0f }

                    val newAttackProg = (current.attackAnimationProgress - dt * 2.8f).coerceAtLeast(0f)
                    val newDashCd = (current.dashCooldown - dt).coerceAtLeast(0f)
                    val stillDashing = current.isDashing && current.attackAnimationProgress > 0.5f

                    val newComboTimer = (current.comboTimer - dt).coerceAtLeast(0f)
                    val newComboCount = if (newComboTimer <= 0f) 0 else current.comboCount

                    current.copy(
                        skillCooldowns = updatedCd,
                        attackAnimationProgress = newAttackProg,
                        dashCooldown = newDashCd,
                        isDashing = stillDashing,
                        comboTimer = newComboTimer,
                        comboCount = newComboCount
                    )
                }

                // 3. Mob AI Loop
                val px = camera.x
                val pz = camera.z
                var nearestTame: MobInstance? = null
                var minTameDist = Float.MAX_VALUE

                for (mob in mobs) {
                    if (mob.state == MobState.DEAD) continue
                    val dist = mob.distanceTo(px, pz)

                    // Track nearest tameable mob for the Tame button
                    if (mob.type.isTameable && dist < 6.0f && dist < minTameDist) {
                        minTameDist = dist
                        nearestTame = mob
                    }

                    // Mob State Machine
                    mob.stateTimer += dt
                    mob.attackCooldown = (mob.attackCooldown - dt).coerceAtLeast(0f)
                    mob.hurtAnimationTimer = (mob.hurtAnimationTimer - dt).coerceAtLeast(0f)

                    if (mob.state == MobState.TELEGRAPH_AOE) {
                        // In middle of AoE wind-up!
                        if (mob.stateTimer >= 1.2f) {
                            // Execute AoE strike!
                            mob.state = MobState.ATTACKING
                            mob.stateTimer = 0f
                            if (dist <= mob.dangerRingRadius && !_uiState.value.isDashing) {
                                // Hit player!
                                applyDamageToPlayer(mob.attackPower * 1.8f)
                            }
                            mob.dangerRingRadius = 0f
                        }
                    } else if (dist <= 3.2f) {
                        // In melee range -> attack
                        if (mob.attackCooldown <= 0f) {
                            if (mob.type.isBoss && Random.nextFloat() < 0.4f) {
                                // Boss casts telegraphed AoE
                                mob.state = MobState.TELEGRAPH_AOE
                                mob.stateTimer = 0f
                                mob.dangerRingRadius = 8f
                                mob.attackCooldown = 4.5f
                            } else {
                                // Normal attack
                                mob.state = MobState.ATTACKING
                                mob.attackCooldown = 2.0f
                                if (!_uiState.value.isDashing) {
                                    applyDamageToPlayer(mob.attackPower)
                                }
                            }
                        }
                    } else if (dist <= 16f) {
                        // Chase player
                        mob.state = MobState.CHASE
                        val dx = (px - mob.x) / dist
                        val dz = (pz - mob.z) / dist
                        val mobSpeed = if (mob.type.isBoss) 2.5f else 3.8f
                        mob.x += dx * mobSpeed * dt
                        mob.z += dz * mobSpeed * dt
                    } else {
                        mob.state = MobState.IDLE
                    }
                }

                _uiState.update { it.copy(nearestTameableMob = nearestTame) }

                // 4. Pet Combat Support
                petAttackTimer += dt
                if (petAttackTimer >= 2.2f && _uiState.value.activePet != null) {
                    petAttackTimer = 0f
                    performPetAutoAttack()
                }

                // 5. Update Floating Damages & Particles
                val iteratorDmg = floatingDamages.iterator()
                while (iteratorDmg.hasNext()) {
                    val fd = iteratorDmg.next()
                    fd.ageSec += dt
                    if (fd.ageSec >= fd.maxAgeSec) iteratorDmg.remove()
                }

                val iteratorPart = particles.iterator()
                while (iteratorPart.hasNext()) {
                    val p = iteratorPart.next()
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    p.z += p.vz * dt
                    p.life -= p.decayRate * dt
                    if (p.life <= 0f) iteratorPart.remove()
                }

                // Check proximity to secret dungeon portals
                val nearPortal = structures.find {
                    it.type == StructureType.SECRET_DUNGEON_PORTAL &&
                            sqrt((it.x - px) * (it.x - px) + (it.z - pz) * (it.z - pz)) < 5.5f
                }
                _uiState.update { it.copy(nearDungeonPortal = nearPortal) }

                delay(16) // ~60fps
            }
        }
    }

    // ---------------- Combat Actions ----------------
    fun onMove(forward: Float, strafe: Float) {
        moveForward = forward
        moveStrafe = strafe
    }

    fun onRotateCamera(deltaYaw: Float, deltaPitch: Float) {
        camera.yawDeg = (camera.yawDeg + deltaYaw) % 360f
        if (camera.yawDeg < 0f) camera.yawDeg += 360f
        camera.pitchDeg = (camera.pitchDeg + deltaPitch).coerceIn(-42f, 42f)
    }

    fun performNormalAttack() {
        val current = _uiState.value.character ?: return
        _uiState.update {
            it.copy(
                attackAnimationProgress = 1.0f,
                comboCount = it.comboCount + 1,
                comboTimer = 3.5f,
                petSynergyGauge = (it.petSynergyGauge + 6f).coerceAtMost(100f)
            )
        }

        // Damage detection in front of player
        val px = camera.x
        val pz = camera.z
        val yawRad = Math.toRadians(camera.yawDeg.toDouble()).toFloat()
        val forwardX = sin(yawRad)
        val forwardZ = cos(yawRad)

        var hitAny = false
        for (mob in mobs) {
            if (mob.state == MobState.DEAD) continue
            val dist = mob.distanceTo(px, pz)
            if (dist <= 5.5f) {
                // Check dot product for field of view
                val toMobX = (mob.x - px) / dist
                val toMobZ = (mob.z - pz) / dist
                val dot = forwardX * toMobX + forwardZ * toMobZ
                if (dot > 0.45f) { // In front of player
                    hitAny = true
                    val isCrit = Random.nextFloat() < (0.15f + (current.level * 0.01f))
                    val baseDmg = 120f + (current.level * 28f)
                    val critMult = if (isCrit) 2.2f else 1.0f
                    val totalDmg = baseDmg * critMult * Random.nextFloat().let { 0.9f + it * 0.2f }

                    applyDamageToMob(mob, totalDmg, isCrit, "PHYSICAL")
                }
            }
        }

        // Spawn attack particles
        for (i in 0..5) {
            particles.add(
                Particle3D(
                    x = px + forwardX * 2.5f + (Random.nextFloat() - 0.5f),
                    y = camera.y + (Random.nextFloat() - 0.5f),
                    z = pz + forwardZ * 2.5f + (Random.nextFloat() - 0.5f),
                    vx = (Random.nextFloat() - 0.5f) * 4f,
                    vy = Random.nextFloat() * 3f,
                    vz = (Random.nextFloat() - 0.5f) * 4f,
                    color = Color(0xFF00E5FF),
                    size = 12f
                )
            )
        }
    }

    fun castSkill(skillIndex: Int) {
        val char = _uiState.value.character ?: return
        val skills = _uiState.value.selectedClass.getSkills()
        if (skillIndex !in skills.indices) return
        val skill = skills[skillIndex]

        val cd = _uiState.value.skillCooldowns[skill.id] ?: 0f
        if (cd > 0f) return
        if (char.mp < skill.mpCost) {
            showBanner("Not enough Mana! Drink an Astral Ether potion!")
            return
        }

        // Consume MP & set cooldown
        val newMp = (char.mp - skill.mpCost).coerceAtLeast(0f)
        val updatedCharacter = char.copy(mp = newMp)
        viewModelScope.launch { repository.saveCharacter(updatedCharacter) }

        _uiState.update {
            val map = it.skillCooldowns.toMutableMap()
            map[skill.id] = skill.cooldownSec
            it.copy(
                skillCooldowns = map,
                attackAnimationProgress = 1.0f,
                comboCount = it.comboCount + 2,
                comboTimer = 4f,
                petSynergyGauge = (it.petSynergyGauge + 14f).coerceAtMost(100f)
            )
        }

        if (skill.isUltimate) {
            // Trigger dramatic anime cut-in!
            triggerUltimateCutIn(skill.name)
        }

        // Execute Skill Damage (AoE blast)
        val px = camera.x
        val pz = camera.z
        val aoeRadius = if (skill.isUltimate) 30f else 9f

        for (mob in mobs) {
            if (mob.state == MobState.DEAD) continue
            val dist = mob.distanceTo(px, pz)
            if (dist <= aoeRadius) {
                val isCrit = Random.nextFloat() < 0.35f
                val dmg = (280f + char.level * 60f) * skill.damageMultiplier * (if (isCrit) 2.5f else 1.0f)
                applyDamageToMob(mob, dmg, isCrit, skill.effectType)
            }
        }
    }

    fun triggerUltimateCutIn(name: String) {
        _uiState.update { it.copy(ultimateCutInVisible = true, ultimateName = name) }
        viewModelScope.launch {
            delay(1800)
            _uiState.update { it.copy(ultimateCutInVisible = false) }
        }
    }

    fun performDash() {
        if (_uiState.value.dashCooldown > 0f) return
        _uiState.update {
            it.copy(
                isDashing = true,
                dashCooldown = 1.6f,
                attackAnimationProgress = 0.8f
            )
        }
        viewModelScope.launch {
            delay(400)
            _uiState.update { it.copy(isDashing = false) }
        }
    }

    fun triggerPetSynergyUltimate() {
        val pet = _uiState.value.activePet ?: return
        if (_uiState.value.petSynergyGauge < 100f) {
            showBanner("Pet Synergy Gauge not full yet!")
            return
        }

        val species = PetSpecies.fromId(pet.speciesId)
        val evoInfo = species.evolutions.getOrNull(pet.evolutionStage - 1) ?: species.evolutions[0]

        triggerUltimateCutIn("PET SYNERGY: ${evoInfo.synergySkillName}")
        _uiState.update { it.copy(petSynergyGauge = 0f) }

        // Massive screen-wide blast
        val px = camera.x
        val pz = camera.z
        for (mob in mobs) {
            if (mob.state == MobState.DEAD) continue
            val dist = mob.distanceTo(px, pz)
            if (dist <= 25f) {
                val dmg = (800f + pet.level * 120f) * (pet.evolutionStage * 1.5f)
                applyDamageToMob(mob, dmg, true, "PET_SYNERGY")
            }
        }

        showBanner("Unleashed ${evoInfo.synergySkillName} with ${pet.name}!")
    }

    private fun performPetAutoAttack() {
        val pet = _uiState.value.activePet ?: return
        val px = camera.x
        val pz = camera.z
        val target = mobs.filter { it.state != MobState.DEAD && it.distanceTo(px, pz) <= 12f }
            .minByOrNull { it.distanceTo(px, pz) } ?: return

        val dmg = (pet.attackPower + (pet.level * 15f)) * (pet.evolutionStage * 0.8f)
        applyDamageToMob(target, dmg, false, "PET_LIGHT")

        // Add pet exp
        val newPetExp = pet.exp + 25
        if (newPetExp >= pet.maxExp) {
            val updatedPet = pet.copy(
                level = pet.level + 1,
                exp = newPetExp - pet.maxExp,
                maxExp = (pet.maxExp * 1.35f).toInt(),
                attackPower = pet.attackPower + 18
            )
            viewModelScope.launch { repository.updatePet(updatedPet) }
            showBanner("${pet.name} leveled up to Lv. ${updatedPet.level}!")
        } else {
            viewModelScope.launch { repository.updatePet(pet.copy(exp = newPetExp)) }
        }
    }

    private fun applyDamageToMob(mob: MobInstance, damage: Float, isCrit: Boolean, effectType: String) {
        mob.currentHp -= damage
        mob.hurtAnimationTimer = 0.3f

        // Add floating damage number
        floatingDamages.add(
            FloatingDamageNumber(
                id = System.nanoTime(),
                text = if (isCrit) "CRIT! ${damage.toInt()}" else "${damage.toInt()}",
                x = mob.x + (Random.nextFloat() - 0.5f),
                y = mob.y + 1.8f,
                z = mob.z,
                color = if (isCrit) Color(0xFFFFD54F) else Color.White,
                isCritical = isCrit
            )
        )

        // Death & EXP check
        if (mob.currentHp <= 0f) {
            mob.state = MobState.DEAD
            gainPlayerRewards(mob.expYield, mob.goldYield, mob.name, mob.type.isBoss)
        }
    }

    private fun applyDamageToPlayer(damage: Float) {
        val char = _uiState.value.character ?: return
        val newHp = (char.hp - damage).coerceAtLeast(0f)
        val updated = char.copy(hp = newHp)
        viewModelScope.launch { repository.saveCharacter(updated) }

        floatingDamages.add(
            FloatingDamageNumber(
                id = System.nanoTime(),
                text = "-${damage.toInt()}",
                x = camera.x,
                y = camera.y,
                z = camera.z + 1f,
                color = Color(0xFFFF1744),
                isCritical = true
            )
        )

        if (newHp <= 0f) {
            // Respawn with full HP in village
            showBanner("Defeated! Returning to Komorebi Village...")
            teleportToZone(ZoneType.KOMOREBI_VILLAGE)
            viewModelScope.launch {
                repository.saveCharacter(char.copy(hp = char.maxHp, mp = char.maxMp))
            }
        }
    }

    private fun gainPlayerRewards(exp: Int, gold: Int, mobName: String, isBoss: Boolean) {
        val char = _uiState.value.character ?: return
        var newExp = char.currentExp + exp
        var newLevel = char.level
        var newMaxExp = char.maxExp
        var newSkillPoints = char.skillPoints
        var leveledUp = false

        while (newExp >= newMaxExp) {
            newExp -= newMaxExp
            newLevel++
            newMaxExp = (newMaxExp * 1.4f).toInt()
            newSkillPoints += 3
            leveledUp = true
        }

        val updated = char.copy(
            level = newLevel,
            currentExp = newExp,
            maxExp = newMaxExp,
            gold = char.gold + gold,
            skillPoints = newSkillPoints,
            hp = if (leveledUp) char.maxHp + (newLevel * 100f) else char.hp,
            maxHp = if (leveledUp) char.maxHp + (newLevel * 100f) else char.maxHp
        )

        viewModelScope.launch {
            repository.saveCharacter(updated)

            if (isBoss) {
                // Drop mythic evolution shard!
                repository.insertOrUpdateItem(
                    InventoryEntity(
                        itemId = "item_evo_shard_${System.currentTimeMillis()}",
                        name = "Zenith Evolution Shard",
                        description = "Crystallized starlight from a defeated boss. Catalyzes pet & class evolution.",
                        category = "EVOLUTION",
                        quantity = 2,
                        rarity = "MYTHIC"
                    )
                )
                showBanner("BOSS DEFEATED! Received 2x Zenith Evolution Shards & +$exp EXP!")
            } else if (leveledUp) {
                showBanner("LEVEL UP! Reached Lv. $newLevel! +3 Skill Points earned!")
            }
        }
    }

    // ---------------- Pet Taming ----------------
    fun tameNearestMob() {
        val mob = _uiState.value.nearestTameableMob ?: return
        val tamingOrbs = _uiState.value.inventory.find { it.itemId == "item_taming_orb" }
        if (tamingOrbs == null || tamingOrbs.quantity <= 0) {
            showBanner("No Astral Taming Orbs! Purchase them or find in chests.")
            return
        }

        val speciesId = mob.type.tameableSpeciesId ?: "STAR_FOX"
        val species = PetSpecies.fromId(speciesId)

        viewModelScope.launch {
            // Consume 1 orb
            if (tamingOrbs.quantity > 1) {
                repository.insertOrUpdateItem(tamingOrbs.copy(quantity = tamingOrbs.quantity - 1))
            } else {
                repository.insertOrUpdateItem(tamingOrbs.copy(quantity = 0))
            }

            // Insert new pet
            val newPet = PetEntity(
                speciesId = speciesId,
                name = "${species.baseName} (${mob.name})",
                level = mob.level,
                exp = 0,
                maxExp = 120,
                evolutionStage = 1,
                attackPower = 45 + (mob.level * 8),
                loyalty = 100,
                isActive = true
            )
            val newId = repository.insertPet(newPet)
            repository.setActivePet(newId.toInt())

            mob.state = MobState.DEAD // Tamed!
            showBanner("SUCCESS! Tamed ${species.baseName}! It is now your active companion!")
        }
    }

    // ---------------- Pet Evolution ----------------
    fun evolvePet(pet: PetEntity) {
        if (pet.evolutionStage >= 3) {
            showBanner("${pet.name} is already at Maximum Zenith Evolution!")
            return
        }

        val evoShards = _uiState.value.inventory.find { it.category == "EVOLUTION" && it.quantity > 0 }
        if (evoShards == null) {
            showBanner("Need Zenith Evolution Shards (Defeat Secret Dungeon Bosses)!")
            return
        }

        val newStage = pet.evolutionStage + 1
        val species = PetSpecies.fromId(pet.speciesId)
        val evoInfo = species.evolutions[newStage - 1]

        val updatedPet = pet.copy(
            evolutionStage = newStage,
            name = evoInfo.stageName,
            attackPower = pet.attackPower + evoInfo.attackBonus
        )

        viewModelScope.launch {
            if (evoShards.quantity > 1) {
                repository.insertOrUpdateItem(evoShards.copy(quantity = evoShards.quantity - 1))
            } else {
                repository.insertOrUpdateItem(evoShards.copy(quantity = 0))
            }
            repository.updatePet(updatedPet)
            showBanner("CONGRATULATIONS! ${pet.name} evolved into [${evoInfo.stageName}]!")
        }
    }

    fun setActivePet(petId: Int) {
        viewModelScope.launch {
            repository.setActivePet(petId)
        }
    }

    // ---------------- Skill Tree ----------------
    fun upgradeSkillNode(nodeId: String) {
        val char = _uiState.value.character ?: return
        if (char.skillPoints <= 0) {
            showBanner("No Skill Points available! Level up to earn more.")
            return
        }

        val currentRank = _uiState.value.unlockedSkills.find { it.nodeId == nodeId }?.currentRank ?: 0
        if (currentRank >= 5) {
            showBanner("Skill is already at MAX Rank!")
            return
        }

        viewModelScope.launch {
            repository.saveSkillNode(
                SkillNodeEntity(
                    characterClass = char.characterClass,
                    nodeId = nodeId,
                    currentRank = currentRank + 1
                )
            )
            repository.saveCharacter(char.copy(skillPoints = char.skillPoints - 1))
            showBanner("Skill rank upgraded!")
        }
    }

    // ---------------- Character Creation ----------------
    fun createCharacter(
        name: String,
        classType: ClassType,
        gender: String,
        hairStyle: Int,
        hairColorHex: String,
        eyeColorHex: String,
        outfitStyle: Int,
        outfitColorHex: String,
        auraType: String
    ) {
        val newChar = CharacterEntity(
            id = 1,
            name = name.ifBlank { "Zenith Traveler" },
            characterClass = classType.name,
            gender = gender,
            hairStyle = hairStyle,
            hairColorHex = hairColorHex,
            eyeColorHex = eyeColorHex,
            outfitStyle = outfitStyle,
            outfitColorHex = outfitColorHex,
            auraType = auraType,
            title = classType.title,
            level = 1,
            currentExp = 0,
            maxExp = 100,
            hp = classType.baseHp,
            maxHp = classType.baseHp,
            mp = classType.baseMp,
            maxMp = classType.baseMp,
            gold = 3000,
            skillPoints = 5,
            classEvolutionStage = 1,
            currentZoneId = ZoneType.VERDANT_PLAINS.id
        )

        viewModelScope.launch {
            repository.saveCharacter(newChar)
            _uiState.update {
                it.copy(
                    character = newChar,
                    selectedClass = classType,
                    showCharacterCreator = false
                )
            }
            loadZoneEnvironment(ZoneType.VERDANT_PLAINS)
        }
    }

    // ---------------- World Teleport ----------------
    fun teleportToZone(zone: ZoneType) {
        val char = _uiState.value.character ?: return
        camera.x = 0f
        camera.z = 0f
        camera.yawDeg = 0f
        _uiState.update { it.copy(currentZone = zone, showWorldMap = false, showDungeonModal = false) }
        loadZoneEnvironment(zone)

        viewModelScope.launch {
            repository.saveCharacter(char.copy(currentZoneId = zone.id, posX = 0f, posZ = 0f))
        }
        showBanner("Arrived at ${zone.displayName}!")
    }

    // ---------------- UI Dialog Controls ----------------
    fun toggleSkillTree(show: Boolean) = _uiState.update { it.copy(showSkillTree = show) }
    fun togglePetSanctuary(show: Boolean) = _uiState.update { it.copy(showPetSanctuary = show) }
    fun toggleWorldMap(show: Boolean) = _uiState.update { it.copy(showWorldMap = show) }
    fun toggleInventory(show: Boolean) = _uiState.update { it.copy(showInventory = show) }
    fun toggleDungeonModal(show: Boolean) = _uiState.update { it.copy(showDungeonModal = show) }

    fun useItem(item: InventoryEntity) {
        val char = _uiState.value.character ?: return
        if (item.quantity <= 0) return

        viewModelScope.launch {
            when (item.itemId) {
                "item_potion_hp" -> {
                    val newHp = (char.hp + 500f).coerceAtMost(char.maxHp)
                    repository.saveCharacter(char.copy(hp = newHp))
                    showBanner("Used Celestial Nectar! Restored 500 HP.")
                }
                "item_potion_mp" -> {
                    val newMp = (char.mp + 300f).coerceAtMost(char.maxMp)
                    repository.saveCharacter(char.copy(mp = newMp))
                    showBanner("Used Astral Ether! Restored 300 MP.")
                }
                else -> {
                    showBanner("Item ready in your inventory.")
                }
            }

            if (item.quantity > 1) {
                repository.insertOrUpdateItem(item.copy(quantity = item.quantity - 1))
            } else {
                repository.insertOrUpdateItem(item.copy(quantity = 0))
            }
        }
    }

    private fun showBanner(msg: String) {
        _uiState.update { it.copy(bannerNotification = msg) }
        viewModelScope.launch {
            delay(3200)
            _uiState.update { it.copy(bannerNotification = null) }
        }
    }
}
