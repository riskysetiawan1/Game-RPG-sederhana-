package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.entity.InventoryEntity
import com.example.data.local.entity.PetEntity
import com.example.model.PetSpecies

@Composable
fun PetSanctuaryDialog(
    allPets: List<PetEntity>,
    activePet: PetEntity?,
    inventory: List<InventoryEntity>,
    onSetActivePet: (petId: Int) -> Unit,
    onEvolvePet: (pet: PetEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val evoShards = inventory.find { it.category == "EVOLUTION" }?.quantity ?: 0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE60A0817))
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("pet_sanctuary_modal"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF16102C)),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF5722)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SANCTUARY JINAKIN PET & EVOLUSI",
                                color = Color(0xFFFFD54F),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Pet Bertarung Otomatis & Memiliki Skill Sinergi Pamungkas!",
                                color = Color(0xFF80D8FF),
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    // Pet Showcase Banner
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_pets_showcase),
                                contentDescription = "Pet Evolution Art",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color(0xCC0E0922))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Shards Evolusi Tersedia: $evoShards Shard",
                                    color = Color(0xFFFFD54F),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Pet List
                    if (allPets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada Pet yang dijinakkan.\nGunakan Astral Taming Orb di dekat Slime, Chocobit, atau Wolf di Open World!",
                                color = Color(0xFFB0BEC5),
                                fontSize = 13.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(allPets) { pet ->
                                val species = PetSpecies.fromId(pet.speciesId)
                                val currentEvo = species.evolutions.getOrNull(pet.evolutionStage - 1) ?: species.evolutions[0]
                                val isMaxEvo = pet.evolutionStage >= 3
                                val nextEvo = species.evolutions.getOrNull(pet.evolutionStage)

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (pet.isActive) Color(0xFF2E1C5E) else Color(0xFF1E1638)
                                    ),
                                    border = if (pet.isActive) CardDefaults.outlinedCardBorder().copy(
                                        brush = Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFFFFD54F)))
                                    ) else null
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Pet Avatar
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(CircleShape)
                                                    .background(species.themeColor.copy(alpha = 0.25f))
                                                    .border(2.dp, species.themeColor, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = when (pet.speciesId) {
                                                        "STAR_FOX" -> "🦊"
                                                        "EMBER_DRAKE" -> "🐲"
                                                        "AQUA_SLIME" -> "💧"
                                                        "SHADOW_PANTHER" -> "🐆"
                                                        else -> "🐾"
                                                    },
                                                    fontSize = 24.sp
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(12.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = pet.name,
                                                        color = Color.White,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Stage ${pet.evolutionStage} Evo",
                                                        color = Color(0xFFFFD54F),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Text(
                                                    text = "Lv. ${pet.level} • Elemen: ${species.element} • Bonus ATK: +${pet.attackPower}",
                                                    color = Color(0xFF80D8FF),
                                                    fontSize = 11.sp
                                                )
                                            }

                                            // Active Toggle Button
                                            if (pet.isActive) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF00E676))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text("AKTIF", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                                }
                                            } else {
                                                Button(
                                                    onClick = { onSetActivePet(pet.id) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
                                                ) {
                                                    Text("PILIH", fontSize = 11.sp)
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // EXP Bar
                                        val expRatio = (pet.exp.toFloat() / pet.maxExp.toFloat()).coerceIn(0f, 1f)
                                        LinearProgressIndicator(
                                            progress = { expRatio },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = Color(0xFFFFD54F),
                                            trackColor = Color(0xFF2C2442)
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Pet Synergy Skill Details
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF140D26)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = "★ SKILL SINERGI: ${currentEvo.synergySkillName}",
                                                    color = Color(0xFFFFD54F),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = currentEvo.synergySkillDesc,
                                                    color = Color(0xFFCFD8DC),
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Evolve Action Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (isMaxEvo) {
                                                Text(
                                                    text = "★ Supreme Zenith Evolution Maxed!",
                                                    color = Color(0xFFFFD54F),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            } else {
                                                Text(
                                                    text = "Next: ${nextEvo?.stageName} (+${nextEvo?.attackBonus} ATK)",
                                                    color = Color(0xFF69F0AE),
                                                    fontSize = 11.sp
                                                )
                                                Button(
                                                    onClick = { onEvolvePet(pet) },
                                                    enabled = evoShards > 0,
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color(0xFFFF6F00),
                                                        disabledContainerColor = Color(0xFF33274D)
                                                    )
                                                ) {
                                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("EVOLVE (1 Shard)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
    }
}
