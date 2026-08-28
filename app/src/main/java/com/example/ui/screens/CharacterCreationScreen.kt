package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClassType
import com.example.model.CustomizationOptions

@Composable
fun CharacterCreationScreen(
    onCharacterCreated: (
        name: String,
        classType: ClassType,
        gender: String,
        hairStyle: Int,
        hairColorHex: String,
        eyeColorHex: String,
        outfitStyle: Int,
        outfitColorHex: String,
        auraType: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("Astral Traveler") }
    var selectedClass by remember { mutableStateOf(ClassType.VANGUARD) }
    var selectedGender by remember { mutableStateOf("FEMALE") }
    var selectedHairStyle by remember { mutableIntStateOf(0) }
    var selectedHairColor by remember { mutableStateOf(CustomizationOptions.hairColors[0]) }
    var selectedEyeColor by remember { mutableStateOf(CustomizationOptions.eyeColors[0]) }
    var selectedOutfitStyle by remember { mutableIntStateOf(0) }
    var selectedOutfitColor by remember { mutableStateOf(CustomizationOptions.outfitColors[0]) }
    var selectedAura by remember { mutableStateOf(CustomizationOptions.auraTypes[0]) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F0C29), Color(0xFF1E1435), Color(0xFF140D26))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Text(
                text = "ZENITH SAGA: ANIME CHRONICLES",
                color = Color(0xFFFFD54F),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Kustomisasi Karakter & Pemilihan Class MMORPG",
                color = Color(0xFFB0BEC5),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Class Showcase Hero Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1530))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_character_classes),
                        contentDescription = "Character Classes Artwork",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xDD0E0820))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = selectedClass.displayName,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedClass.title} • Senjata: ${selectedClass.primaryWeapon} • Elemen: ${selectedClass.elementalAffinity}",
                            color = Color(0xFFFFD54F),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Class Selection Row
            Text(
                text = "PILIH CLASS KARAKTER",
                color = Color(0xFF80D8FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClassType.entries.forEach { cls ->
                    val isSelected = selectedClass == cls
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedClass = cls }
                            .testTag("class_${cls.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF311B92) else Color(0xFF1F1A36)
                        ),
                        border = if (isSelected) CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFFFFD54F)))) else null
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = cls.displayName.replace("Zenith ", "").replace("Iron ", "").replace("Shadow ", "").replace("Arcane ", ""),
                                color = if (isSelected) Color(0xFFFFD54F) else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = cls.elementalAffinity.split(" ").firstOrNull() ?: "",
                                color = Color(0xFF90CAF9),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Name Input
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Petualang Anime", color = Color(0xFFB0BEC5)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00E5FF),
                    unfocusedBorderColor = Color(0xFF5C6BC0)
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("character_name_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Gender Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("FEMALE" to "Anime Pahlawan (Wanita)", "MALE" to "Anime Pendekar (Pria)").forEach { (genderKey, label) ->
                    val isSel = selectedGender == genderKey
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedGender = genderKey },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSel) Color(0xFF3F51B5) else Color(0xFF1E1A33)
                        )
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hair Style Selector
            Text(
                text = "GAYA RAMBUT ANIME",
                color = Color(0xFF80D8FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CustomizationOptions.hairStyles.indices.toList()) { index ->
                    val isSel = selectedHairStyle == index
                    Card(
                        modifier = Modifier.clickable { selectedHairStyle = index },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSel) Color(0xFF512DA8) else Color(0xFF1E1A33)
                        )
                    ) {
                        Text(
                            text = CustomizationOptions.hairStyles[index],
                            color = if (isSel) Color(0xFFFFD54F) else Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hair Color Palette
            Text(
                text = "WARNA RAMBUT (Cel-Shaded)",
                color = Color(0xFF80D8FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CustomizationOptions.hairColors.forEach { pal ->
                    val isSel = selectedHairColor.id == pal.id
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(pal.color)
                            .border(
                                width = if (isSel) 3.dp else 1.dp,
                                color = if (isSel) Color.White else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { selectedHairColor = pal },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSel) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Eye Color Palette
            Text(
                text = "WARNA MATA ANIME",
                color = Color(0xFF80D8FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CustomizationOptions.eyeColors.forEach { pal ->
                    val isSel = selectedEyeColor.id == pal.id
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(pal.color)
                            .border(
                                width = if (isSel) 3.dp else 1.dp,
                                color = if (isSel) Color.White else Color.Gray,
                                shape = CircleShape
                            )
                            .clickable { selectedEyeColor = pal },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSel) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Elemental Aura Choice
            Text(
                text = "AURA ELEMEN SAGA",
                color = Color(0xFF80D8FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CustomizationOptions.auraTypes) { aura ->
                    val isSel = selectedAura.id == aura.id
                    Card(
                        modifier = Modifier.clickable { selectedAura = aura },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSel) Color(0xFF311B92) else Color(0xFF1E1A33)
                        ),
                        border = if (isSel) CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(aura.glowColor, Color.White))) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(aura.glowColor))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = aura.name,
                                color = if (isSel) Color(0xFFFFD54F) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Start Game Button
            Button(
                onClick = {
                    onCharacterCreated(
                        name,
                        selectedClass,
                        selectedGender,
                        selectedHairStyle,
                        selectedHairColor.hexString,
                        selectedEyeColor.hexString,
                        selectedOutfitStyle,
                        selectedOutfitColor.hexString,
                        selectedAura.id
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("create_character_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF6F00)
                )
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MEMULAI PETUALANGAN OPEN WORLD",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
