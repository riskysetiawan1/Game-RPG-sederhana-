package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalMall
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.World3DViewport
import com.example.model.ClassType
import com.example.model.PetSpecies
import com.example.ui.components.DungeonEntranceDialog
import com.example.ui.components.InventoryDialog
import com.example.ui.components.PetSanctuaryDialog
import com.example.ui.components.SkillTreeDialog
import com.example.ui.components.WorldMapDialog
import com.example.viewmodel.GameViewModel
import kotlin.math.sqrt

@Composable
fun GameWorldScreen(
    viewModel: GameViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val character = uiState.character ?: return
    val selectedClass = uiState.selectedClass
    val skills = remember(selectedClass) { selectedClass.getSkills() }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. First-Person 3D Viewport
        World3DViewport(
            camera = viewModel.camera,
            zone = uiState.currentZone,
            structures = viewModel.structures,
            mobs = viewModel.mobs,
            floatingDamages = viewModel.floatingDamages,
            particles = viewModel.particles,
            playerClass = selectedClass,
            attackAnimationProgress = uiState.attackAnimationProgress,
            isDashing = uiState.isDashing,
            activePet = uiState.activePet,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Right Side Touch Drag Area for 360-degree Camera Look
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 180.dp) // Leave left side for movement joystick
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        // Horizontal drag = yaw, Vertical drag = pitch
                        viewModel.onRotateCamera(
                            deltaYaw = dragAmount.x * 0.22f,
                            deltaPitch = -dragAmount.y * 0.18f
                        )
                    }
                }
        )

        // 3. Top HUD: Player Status & Menu Actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 12.dp, start = 12.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Player Status Card
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xCC110B24)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Class Avatar Icon
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF311B92))
                                .border(2.dp, Color(0xFFFFD54F), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (selectedClass) {
                                    ClassType.VANGUARD -> "⚔️"
                                    ClassType.MAGE -> "🔮"
                                    ClassType.WARRIOR -> "🛡️"
                                    ClassType.ASSASSIN -> "🗡️"
                                },
                                fontSize = 22.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = character.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Lv. ${character.level}",
                                    color = Color(0xFFFFD54F),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            // HP Bar
                            val hpRatio = (character.hp / character.maxHp).coerceIn(0f, 1f)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("HP", color = Color(0xFFE57373), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                LinearProgressIndicator(
                                    progress = { hpRatio },
                                    modifier = Modifier
                                        .width(90.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (hpRatio > 0.35f) Color(0xFF00E676) else Color(0xFFFF1744),
                                    trackColor = Color(0xFF37474F)
                                )
                            }

                            // MP Bar
                            val mpRatio = (character.mp / character.maxMp).coerceIn(0f, 1f)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("MP", color = Color(0xFF64B5F6), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(4.dp))
                                LinearProgressIndicator(
                                    progress = { mpRatio },
                                    modifier = Modifier
                                        .width(90.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = Color(0xFF00B0FF),
                                    trackColor = Color(0xFF37474F)
                                )
                            }
                        }
                    }
                }

                // Quick Action Navigation Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudIconButton(
                        icon = "🌟",
                        label = "Skill",
                        badge = if (character.skillPoints > 0) "${character.skillPoints}" else null,
                        testTag = "btn_open_skills",
                        onClick = { viewModel.toggleSkillTree(true) }
                    )
                    HudIconButton(
                        icon = "🐾",
                        label = "Pet",
                        badge = if (uiState.petSynergyGauge >= 100f) "MAX" else null,
                        testTag = "btn_open_pets",
                        onClick = { viewModel.togglePetSanctuary(true) }
                    )
                    HudIconButton(
                        icon = "🗺️",
                        label = "Map",
                        testTag = "btn_open_map",
                        onClick = { viewModel.toggleWorldMap(true) }
                    )
                    HudIconButton(
                        icon = "🎒",
                        label = "Bag",
                        testTag = "btn_open_bag",
                        onClick = { viewModel.toggleInventory(true) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Current Zone Pill & Active Pet Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Zone Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xAA0E0B1F))
                        .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "📍 ${uiState.currentZone.displayName}",
                        color = Color(0xFF80D8FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Active Pet Pill
                if (uiState.activePet != null) {
                    val pet = uiState.activePet!!
                    val species = PetSpecies.fromId(pet.speciesId)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xAA0E0B1F))
                            .border(1.dp, species.themeColor, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🐾 ${pet.name} (Lv.${pet.level}) Sinergi: ${uiState.petSynergyGauge.toInt()}%",
                            color = species.themeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. Center Crosshair (Genshin / First-Person Anime Style)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(16.dp)
                .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
        )

        // 5. Dynamic Context Action Prompts (Center Screen)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tame Mob Button
            if (uiState.nearestTameableMob != null) {
                val tameMob = uiState.nearestTameableMob!!
                Card(
                    modifier = Modifier
                        .clickable { viewModel.tameNearestMob() }
                        .testTag("btn_tame_mob"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xEE311B92)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFF00E5FF)))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔮", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "JINAKKAN ${tameMob.name.uppercase()} (Gunakan Astral Orb)",
                            color = Color(0xFFFFD54F),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secret Dungeon Portal Prompt
            if (uiState.nearDungeonPortal != null) {
                val portal = uiState.nearDungeonPortal!!
                Card(
                    modifier = Modifier
                        .clickable { viewModel.toggleDungeonModal(true) }
                        .testTag("btn_enter_dungeon"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xEEB71C1C)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFF1744), Color(0xFFFFD54F)))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚔️", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = portal.interactPrompt ?: "BUKA DUNGEON RAHASIA",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // 6. Virtual Analog Joystick (Bottom Left)
        VirtualJoystick(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, bottom = 28.dp),
            onMove = { fwd, str -> viewModel.onMove(fwd, str) }
        )

        // 7. Combat Action Buttons Cluster (Bottom Right)
        CombatActionCluster(
            classType = selectedClass,
            skills = skills,
            skillCooldowns = uiState.skillCooldowns,
            petSynergyGauge = uiState.petSynergyGauge,
            dashCooldown = uiState.dashCooldown,
            comboCount = uiState.comboCount,
            onNormalAttack = { viewModel.performNormalAttack() },
            onCastSkill = { idx -> viewModel.castSkill(idx) },
            onDash = { viewModel.performDash() },
            onPetSynergy = { viewModel.triggerPetSynergyUltimate() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 20.dp)
        )

        // 8. Bottom MMORPG World Chat Bar
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.55f)
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xAA080614))
        ) {
            val lastChat = uiState.worldChatMessages.lastOrNull() ?: "[World] Zenith Online: Selamat datang!"
            Text(
                text = lastChat,
                color = Color(0xFFCFD8DC),
                fontSize = 10.sp,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        // 9. Floating Banner Announcement (Top Center)
        AnimatedVisibility(
            visible = uiState.bannerNotification != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 90.dp)
        ) {
            if (uiState.bannerNotification != null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF261447)),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFF00E5FF)))
                    )
                ) {
                    Text(
                        text = uiState.bannerNotification!!,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // 10. Dramatic Anime Ultimate Cut-In Overlay
        AnimatedVisibility(
            visible = uiState.ultimateCutInVisible,
            enter = slideInHorizontally() + fadeIn(),
            exit = slideOutHorizontally() + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xB30A051A)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "★ ASTRONOMICAL BURST ★",
                        color = Color(0xFF00E5FF),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    )
                    Text(
                        text = uiState.ultimateName.uppercase(),
                        color = Color(0xFFFFD54F),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 11. Modals & Dialogs
        if (uiState.showSkillTree) {
            SkillTreeDialog(
                character = character,
                classType = selectedClass,
                unlockedSkills = uiState.unlockedSkills,
                onUpgradeSkill = { nodeId -> viewModel.upgradeSkillNode(nodeId) },
                onDismiss = { viewModel.toggleSkillTree(false) }
            )
        }

        if (uiState.showPetSanctuary) {
            PetSanctuaryDialog(
                allPets = uiState.allPets,
                activePet = uiState.activePet,
                inventory = uiState.inventory,
                onSetActivePet = { id -> viewModel.setActivePet(id) },
                onEvolvePet = { pet -> viewModel.evolvePet(pet) },
                onDismiss = { viewModel.togglePetSanctuary(false) }
            )
        }

        if (uiState.showWorldMap) {
            WorldMapDialog(
                currentZone = uiState.currentZone,
                onTeleportToZone = { zone -> viewModel.teleportToZone(zone) },
                onDismiss = { viewModel.toggleWorldMap(false) }
            )
        }

        if (uiState.showInventory) {
            InventoryDialog(
                character = character,
                classType = selectedClass,
                inventory = uiState.inventory,
                onUseItem = { item -> viewModel.useItem(item) },
                onDismiss = { viewModel.toggleInventory(false) }
            )
        }

        if (uiState.showDungeonModal && uiState.nearDungeonPortal != null) {
            DungeonEntranceDialog(
                portalStructure = uiState.nearDungeonPortal!!,
                onEnterDungeon = { zone -> viewModel.teleportToZone(zone) },
                onDismiss = { viewModel.toggleDungeonModal(false) }
            )
        }
    }
}

// ---------------- Virtual Joystick Component ----------------
@Composable
private fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (forward: Float, strafe: Float) -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val maxRadius = 50f

    Box(
        modifier = modifier
            .size(110.dp)
            .clip(CircleShape)
            .background(Color(0x661A1430))
            .border(2.dp, Color(0x9900E5FF), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        offsetX = 0f
                        offsetY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        offsetX = 0f
                        offsetY = 0f
                        onMove(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val newX = offsetX + dragAmount.x
                    val newY = offsetY + dragAmount.y
                    val dist = sqrt(newX * newX + newY * newY)

                    if (dist <= maxRadius) {
                        offsetX = newX
                        offsetY = newY
                    } else {
                        offsetX = (newX / dist) * maxRadius
                        offsetY = (newY / dist) * maxRadius
                    }

                    // Normalize to -1.0 .. 1.0 (Forward is -Y in screen space)
                    val normStrafe = offsetX / maxRadius
                    val normForward = -offsetY / maxRadius
                    onMove(normForward, normStrafe)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Inner Thumb stick
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(Color(0xFF00E5FF), Color(0xFF311B92)))
                )
                .border(1.5.dp, Color.White, CircleShape)
        )
    }
}

// ---------------- Combat Action Buttons Cluster ----------------
@Composable
private fun CombatActionCluster(
    classType: ClassType,
    skills: List<com.example.model.CombatSkill>,
    skillCooldowns: Map<String, Float>,
    petSynergyGauge: Float,
    dashCooldown: Float,
    comboCount: Int,
    onNormalAttack: () -> Unit,
    onCastSkill: (Int) -> Unit,
    onDash: () -> Unit,
    onPetSynergy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(190.dp)) {
        // Big Normal Attack Button (Bottom Right)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(76.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(Color(0xFFFF9100), Color(0xFFD50000)))
                )
                .border(2.5.dp, Color(0xFFFFD54F), CircleShape)
                .clickable { onNormalAttack() }
                .testTag("btn_attack"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when (classType) {
                        ClassType.VANGUARD -> "⚔️"
                        ClassType.MAGE -> "🔥"
                        ClassType.WARRIOR -> "🔨"
                        ClassType.ASSASSIN -> "🗡️"
                    },
                    fontSize = 26.sp
                )
                if (comboCount > 1) {
                    Text(
                        text = "${comboCount}x",
                        color = Color(0xFFFFD54F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Skill 1 (Above attack)
        val s1 = skills.getOrNull(0)
        if (s1 != null) {
            val cd = skillCooldowns[s1.id] ?: 0f
            SkillButton(
                icon = "⚡",
                label = s1.name.split(" ").firstOrNull() ?: "Skill",
                cooldown = cd,
                onClick = { onCastSkill(0) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 20.dp)
            )
        }

        // Skill 2 (Upper left of attack)
        val s2 = skills.getOrNull(1)
        if (s2 != null) {
            val cd = skillCooldowns[s2.id] ?: 0f
            SkillButton(
                icon = "❄️",
                label = s2.name.split(" ").firstOrNull() ?: "Skill",
                cooldown = cd,
                onClick = { onCastSkill(1) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp, start = 20.dp)
            )
        }

        // Skill 3: Ultimate Burst (Pulsing golden button)
        val s3 = skills.getOrNull(2)
        if (s3 != null) {
            val cd = skillCooldowns[s3.id] ?: 0f
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        if (cd <= 0f) Brush.radialGradient(listOf(Color(0xFFFFD54F), Color(0xFF651FFF)))
                        else Brush.radialGradient(listOf(Color.Gray, Color.DarkGray))
                    )
                    .border(2.dp, Color(0xFFFFD54F), CircleShape)
                    .clickable(enabled = cd <= 0f) { onCastSkill(2) }
                    .testTag("btn_ultimate"),
                contentAlignment = Alignment.Center
            ) {
                if (cd > 0f) {
                    Text("${cd.toInt()}s", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                } else {
                    Text("👑", fontSize = 24.sp)
                }
            }
        }

        // Dash Button (Bottom Left of attack)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 12.dp)
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    if (dashCooldown <= 0f) Color(0xFF00B0FF) else Color.DarkGray
                )
                .border(1.5.dp, Color.White, CircleShape)
                .clickable(enabled = dashCooldown <= 0f) { onDash() }
                .testTag("btn_dash"),
            contentAlignment = Alignment.Center
        ) {
            Text("💨", fontSize = 20.sp)
        }

        // Pet Synergy Ultimate Button (Top Center)
        val isSynergyFull = petSynergyGauge >= 100f
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (isSynergyFull) Color(0xFFFF6D00) else Color(0x88311B92)
                )
                .border(
                    width = if (isSynergyFull) 2.5.dp else 1.dp,
                    color = if (isSynergyFull) Color(0xFFFFD54F) else Color.Gray,
                    shape = CircleShape
                )
                .clickable(enabled = isSynergyFull) { onPetSynergy() }
                .testTag("btn_pet_synergy"),
            contentAlignment = Alignment.Center
        ) {
            Text(if (isSynergyFull) "🐾!" else "${petSynergyGauge.toInt()}%", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SkillButton(
    icon: String,
    label: String,
    cooldown: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (cooldown <= 0f) Color(0xFF311B92) else Color(0xFF1E1A2C)
            )
            .border(1.5.dp, if (cooldown <= 0f) Color(0xFF00E5FF) else Color.Gray, CircleShape)
            .clickable(enabled = cooldown <= 0f) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (cooldown > 0f) {
            Text("${cooldown.toInt()}s", color = Color(0xFFFFD54F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        } else {
            Text(icon, fontSize = 20.sp)
        }
    }
}

@Composable
private fun HudIconButton(
    icon: String,
    label: String,
    badge: String? = null,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xCC17102B))
                .border(1.dp, Color(0xFF7C4DFF).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(text = icon, fontSize = 16.sp)
            Text(text = label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }

        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(Color(0xFFFF1744))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(text = badge, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
