package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StoryCharacter
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioUiState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldDark
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CineEmerald
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioCardBorder

@Composable
fun CharacterScreen(
    uiState: StudioUiState,
    onGenerateAiCharacter: (role: String, archetype: String) -> Unit,
    onSaveCharacter: (StoryCharacter) -> Unit,
    onDeleteCharacter: (StoryCharacter) -> Unit,
    onPlayAudio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFa = uiState.language == StudioLanguage.FA
    val characters = uiState.characters
    val isGenerating = uiState.isGenerating && uiState.activeEngineAction == "CHARACTER_ENGINE"

    var selectedRole by remember { mutableStateOf("Protagonist") }
    var selectedArchetype by remember { mutableStateOf("Visionary Researcher / پژوهشگر آرمان‌گرا") }

    val roleOptions = listOf(
        "Protagonist" to (if (isFa) "قهرمان اصلی" else "Protagonist"),
        "Antagonist" to (if (isFa) "ضدقهرمان" else "Antagonist"),
        "Mentor" to (if (isFa) "راهنما و کهنه‌کار" else "Mentor"),
        "AI Companion" to (if (isFa) "آگاهی هوشمند / همراه" else "AI Companion")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Character Engine Creator Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFa) "موتور خلق شخصیت با هویت پایدار (Character Engine)" else "AI Character Persona Builder",
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = if (isFa) "نقش دراماتیک در داستان:" else "Narrative Role:", color = IvoryMuted, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        roleOptions.forEach { (roleKey, label) ->
                            val isSel = selectedRole == roleKey
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) ChampagneGold else StudioBlack)
                                    .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedRole = roleKey }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSel) StudioBlack else IvoryMuted,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = selectedArchetype,
                        onValueChange = { selectedArchetype = it },
                        label = { Text(if (isFa) "آرکی‌تایپ، تیپ شخصیتی یا ویژگی‌های رفتاری" else "Archetype & Core Traits") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("character_archetype_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onGenerateAiCharacter(selectedRole, selectedArchetype) },
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("generate_character_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = StudioBlack, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isFa) "در حال مهندسی شخصیت..." else "Synthesizing Persona...", color = StudioBlack, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Add, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "خلق شخصیت جدید با کلید ثبات بصری" else "Generate Character with Continuity Key", color = StudioBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Characters List Header
        item {
            Text(
                text = if (isFa) "کتابخانه شخصیت‌های پروژه (${characters.size})" else "Character Roster (${characters.size})",
                color = ChampagneGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Character Cards
        items(characters) { char ->
            CharacterCard(
                character = char,
                isFa = isFa,
                onPlayVoice = {
                    val sampleLine = if (isFa) {
                        "من ${char.nameFa} هستم. ${char.voiceTone}. ${char.personalityTraits}"
                    } else {
                        "I am ${char.name}. ${char.personalityTraits}"
                    }
                    onPlayAudio(sampleLine)
                },
                onDelete = { onDeleteCharacter(char) }
            )
        }
    }
}

@Composable
private fun CharacterCard(
    character: StoryCharacter,
    isFa: Boolean,
    onPlayVoice: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioCardBg),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Avatar Pill + Role + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(ChampagneGoldDark, ChampagneGold, ChampagneGoldLight)
                                )
                            )
                            .padding(1.5.dp)
                            .clip(CircleShape)
                            .background(StudioBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isFa) character.nameFa.ifBlank { character.name } else character.name,
                            color = IvoryWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${character.role} • ${character.gender} • ${character.age}",
                            color = ChampagneGoldLight,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlayVoice,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ChampagneGold.copy(alpha = 0.15f))
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = "Voice", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = IvoryMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Visual Appearance & Wardrobe
            Text(
                text = if (isFa) "ویژگی‌های ظاهری و چهره:" else "Appearance:",
                color = IvoryMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = character.visualAppearance,
                color = IvoryWhite,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isFa) "پوشش و استایل لباس:" else "Wardrobe & Style:",
                color = IvoryMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = character.wardrobeStyle,
                color = IvoryWhite,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isFa) "طنین و لحن صدا (Audio Profile):" else "Voice Tone Profile:",
                color = IvoryMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = character.voiceTone,
                color = ChampagneGoldLight,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Style Continuity Key (Crucial for Image AI)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(StudioBlack)
                    .border(1.dp, ChampagneGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Column {
                    Text(
                        text = "🔒 CONTINUITY PROMPT KEY (حفظ یکپارچگی چهره در تصاویر)",
                        color = ChampagneGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = character.continuityPrompt,
                        color = IvoryMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
