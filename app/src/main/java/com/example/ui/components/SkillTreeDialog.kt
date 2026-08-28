package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.CharacterEntity
import com.example.data.local.entity.SkillNodeEntity
import com.example.model.ClassType
import com.example.model.SkillBranch
import com.example.model.SkillTreeDatabase

@Composable
fun SkillTreeDialog(
    character: CharacterEntity,
    classType: ClassType,
    unlockedSkills: List<SkillNodeEntity>,
    onUpgradeSkill: (nodeId: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedBranchIndex by remember { mutableIntStateOf(0) }
    val branches = SkillBranch.entries
    val currentBranch = branches[selectedBranchIndex]

    val allNodes = remember(classType) { SkillTreeDatabase.getNodesForClass(classType) }
    val branchNodes = allNodes.filter { it.branch == currentBranch }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE6080614))
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("skill_tree_modal"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF140E26)),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.verticalGradient(listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ASTRAL SKILL TREE & EVOLUSI",
                                color = Color(0xFFFFD54F),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "${classType.displayName} • Lv. ${character.level} (Stage ${character.classEvolutionStage} Evolution)",
                                color = Color(0xFF80D8FF),
                                fontSize = 12.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Skill Points Pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFF311B92))
                                    .border(1.dp, Color(0xFFFFD54F), RoundedCornerShape(20.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "SP: ${character.skillPoints}",
                                    color = Color(0xFFFFD54F),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                    }

                    // Class Evolution Overview Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF20173D))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF7C4DFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "👑", fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                val currentEvoTitle = classType.getEvolutionTitle(character.classEvolutionStage)
                                Text(
                                    text = "Evolusi Saat Ini: $currentEvoTitle",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                val nextEvo = if (character.classEvolutionStage < 3) classType.getEvolutionTitle(character.classEvolutionStage + 1) else null
                                Text(
                                    text = if (nextEvo != null) "Evolusi Selanjutnya: $nextEvo (Lv. 18 & Ascension Node)" else "Status: Max Transcendence Demigod Form!",
                                    color = Color(0xFFFFB74D),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Branch Tabs
                    TabRow(
                        selectedTabIndex = selectedBranchIndex,
                        containerColor = Color(0xFF1B1433),
                        contentColor = Color(0xFFFFD54F),
                        indicator = { tabPositions ->
                            SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedBranchIndex]),
                                color = Color(0xFF00E5FF)
                            )
                        }
                    ) {
                        branches.forEachIndexed { index, branch ->
                            Tab(
                                selected = selectedBranchIndex == index,
                                onClick = { selectedBranchIndex = index },
                                text = {
                                    Text(
                                        text = branch.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedBranchIndex == index) Color(0xFFFFD54F) else Color(0xFF90CAF9)
                                    )
                                }
                            )
                        }
                    }

                    Text(
                        text = currentBranch.subtitle,
                        color = Color(0xFFB0BEC5),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    // Skill Nodes List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(branchNodes) { node ->
                            val entity = unlockedSkills.find { it.nodeId == node.id }
                            val currentRank = entity?.currentRank ?: 0
                            val isUnlocked = currentRank > 0
                            val isMaxed = currentRank >= node.maxRank
                            val meetsLevel = character.level >= node.requiredLevel

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUnlocked) Color(0xFF231845) else Color(0xFF19122F)
                                ),
                                border = if (isMaxed) CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF6D00)))) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Node Icon
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isUnlocked) Color(0xFF311B92) else Color(0xFF130E22))
                                            .border(1.dp, if (isUnlocked) Color(0xFF00E5FF) else Color.DarkGray, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = node.iconSymbol, fontSize = 24.sp)
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Node Info
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = node.name,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "[$currentRank / ${node.maxRank}]",
                                                color = if (isMaxed) Color(0xFFFFD54F) else Color(0xFF00E5FF),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                        Text(
                                            text = node.description,
                                            color = Color(0xFFCFD8DC),
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = node.statBoostDescription,
                                            color = Color(0xFF69F0AE),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!meetsLevel) {
                                            Text(
                                                text = "Memerlukan Lv. ${node.requiredLevel}",
                                                color = Color(0xFFFF5252),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Upgrade Button
                                    Button(
                                        onClick = { onUpgradeSkill(node.id) },
                                        enabled = meetsLevel && !isMaxed && character.skillPoints > 0,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFFF6F00),
                                            disabledContainerColor = Color(0xFF2C2442)
                                        )
                                    ) {
                                        if (isMaxed) {
                                            Text("MAX", fontSize = 11.sp, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                                        } else if (!meetsLevel) {
                                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                        } else {
                                            Text("+1 SP", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
