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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScriptScene
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioTab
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
fun StoryScriptScreen(
    uiState: StudioUiState,
    onGenerateStory: (titleOrTopic: String, genre: String, tone: String) -> Unit,
    onSaveProjectDetails: (title: String, logline: String, synopsis: String, worldBuilding: String) -> Unit,
    onGenerateScriptScene: (heading: String, dramaticGoal: String) -> Unit,
    onSaveScene: (ScriptScene) -> Unit,
    onDeleteScene: (ScriptScene) -> Unit,
    onSelectSceneToDirect: (ScriptScene) -> Unit,
    onPlayAudio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0: Story Engine, 1: Script Engine
    val isFa = uiState.language == StudioLanguage.FA
    val project = uiState.currentProject

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(horizontal = 16.dp)
    ) {
        // Sub-tab switcher: Story Engine vs Script Engine
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioCardBg)
                .border(1.dp, StudioCardBorder, RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (subTab == 0) ChampagneGold else Color.Transparent)
                    .clickable { subTab = 0 }
                    .padding(vertical = 8.dp)
                    .testTag("tab_story_engine"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isFa) "موتور داستان و ایده (Story)" else "Story Engine",
                    color = if (subTab == 0) StudioBlack else IvoryMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (subTab == 1) ChampagneGold else Color.Transparent)
                    .clickable { subTab = 1 }
                    .padding(vertical = 8.dp)
                    .testTag("tab_script_engine"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isFa) "موتور سناریو و فیلمنامه (Script)" else "Script Engine",
                    color = if (subTab == 1) StudioBlack else IvoryMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        if (subTab == 0) {
            StoryEngineView(
                project = project,
                isFa = isFa,
                isGenerating = uiState.isGenerating && uiState.activeEngineAction == "STORY_ENGINE",
                onGenerateStory = onGenerateStory,
                onSave = onSaveProjectDetails
            )
        } else {
            ScriptEngineView(
                scenes = uiState.scenes,
                isFa = isFa,
                isGenerating = uiState.isGenerating && uiState.activeEngineAction == "SCRIPT_ENGINE",
                onGenerateScriptScene = onGenerateScriptScene,
                onSaveScene = onSaveScene,
                onDeleteScene = onDeleteScene,
                onSelectSceneToDirect = onSelectSceneToDirect,
                onPlayAudio = onPlayAudio
            )
        }
    }
}

@Composable
private fun StoryEngineView(
    project: com.example.data.model.StudioProject?,
    isFa: Boolean,
    isGenerating: Boolean,
    onGenerateStory: (String, String, String) -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember(project?.title) { mutableStateOf(project?.title.orEmpty()) }
    var promptTopic by remember { mutableStateOf("") }
    var logline by remember(project?.logline) { mutableStateOf(project?.logline.orEmpty()) }
    var synopsis by remember(project?.synopsis) { mutableStateOf(project?.synopsis.orEmpty()) }
    var worldBuilding by remember(project?.worldBuilding) { mutableStateOf(project?.worldBuilding.orEmpty()) }
    var selectedGenre by remember { mutableStateOf("Sci-Fi / فلسفی") }
    var selectedTone by remember { mutableStateOf("Cinematic, High-Tension") }

    val genres = listOf("Sci-Fi / فلسفی", "Neo-Noir Thriller", "Cyberpunk", "درام تاریخی", "تیزر تبلیغاتی لوکس")
    val tones = listOf("Cinematic & Deep", "Dark & Tense", "Poetic & Atmospheric", "High-Octane Dynamic")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // AI Story Generator Prompt Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isFa) "تولید هوشمند ایده و طرح داستانی" else "AI Story Synthesizer",
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = promptTopic,
                        onValueChange = { promptTopic = it },
                        placeholder = { Text(if (isFa) "ایده اولیه، کلمات کلیدی یا موضوع داستان را وارد کنید..." else "Enter initial story seed, theme, or concept...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("story_prompt_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Genre Chips
                    Text(text = if (isFa) "ژانر داستان:" else "Genre:", color = IvoryMuted, fontSize = 11.sp)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        items(genres) { g ->
                            val isSel = selectedGenre == g
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) ChampagneGold else StudioBlack)
                                    .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedGenre = g }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = g,
                                    color = if (isSel) StudioBlack else IvoryMuted,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            val topic = promptTopic.ifBlank { title.ifBlank { "راز استودیو آفرینا" } }
                            onGenerateStory(topic, selectedGenre, selectedTone)
                        },
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("generate_story_ai_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = StudioBlack, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isFa) "در حال پردازش روایی..." else "Synthesizing Story...", color = StudioBlack, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "تولید لاگ‌لاین و پیرنگ با هوش مصنوعی" else "Generate Logline & Synopsis with AI", color = StudioBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Editable Story Fields
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isFa) "طرح و هویت داستانی پروژه" else "Story Blueprint & Structure",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = if (isFa) "لاگ‌لاین (Logline - یک جمله‌ای جذاب):" else "Logline:", color = IvoryMuted, fontSize = 11.sp)
                    OutlinedTextField(
                        value = logline,
                        onValueChange = { logline = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("logline_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = if (isFa) "خلاصه سناریو (Synopsis):" else "Synopsis:", color = IvoryMuted, fontSize = 11.sp)
                    OutlinedTextField(
                        value = synopsis,
                        onValueChange = { synopsis = it },
                        minLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("synopsis_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = if (isFa) "طراحی جهان و فضا (Worldbuilding):" else "Worldbuilding & Atmosphere:", color = IvoryMuted, fontSize = 11.sp)
                    OutlinedTextField(
                        value = worldBuilding,
                        onValueChange = { worldBuilding = it },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("worldbuilding_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { onSave(title, logline, synopsis, worldBuilding) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("save_story_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isFa) "ذخیره تغییرات داستان" else "Save Story Details", color = StudioBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScriptEngineView(
    scenes: List<ScriptScene>,
    isFa: Boolean,
    isGenerating: Boolean,
    onGenerateScriptScene: (heading: String, dramaticGoal: String) -> Unit,
    onSaveScene: (ScriptScene) -> Unit,
    onDeleteScene: (ScriptScene) -> Unit,
    onSelectSceneToDirect: (ScriptScene) -> Unit,
    onPlayAudio: (String) -> Unit
) {
    var newHeading by remember { mutableStateOf("INT. STUDIO SUITE - NIGHT") }
    var newDramaticGoal by remember { mutableStateOf("افشای یک کشف تازه و ایجاد کنجکاوی دراماتیک") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // AI Script Generator Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFa) "نگارش صحنه جدید با موتور سناریو آفرینا" else "AI Script Scene Writer",
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = newHeading,
                        onValueChange = { newHeading = it },
                        label = { Text(if (isFa) "سرتیتر صحنه (Scene Heading / Slugline)" else "Scene Heading") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("scene_heading_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newDramaticGoal,
                        onValueChange = { newDramaticGoal = it },
                        label = { Text(if (isFa) "هدف دراماتیک و رویداد اصلی صحنه" else "Dramatic Goal / Conflict") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("scene_goal_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onGenerateScriptScene(newHeading, newDramaticGoal) },
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("generate_scene_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = StudioBlack, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isFa) "در حال نگارش فیلمنامه..." else "Scripting Scene...", color = StudioBlack, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.Add, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "نگارش و افزودن صحنه به فیلمنامه" else "Write & Append Scene to Script", color = StudioBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Screenplay Scenes List
        items(scenes) { scene ->
            SceneScreenplayCard(
                scene = scene,
                isFa = isFa,
                onDirect = { onSelectSceneToDirect(scene) },
                onPlayAudio = {
                    val dialogueOnly = scene.dialogueText.lines()
                        .filter { !it.startsWith("(") }
                        .joinToString(" ")
                    onPlayAudio(dialogueOnly.ifBlank { scene.actionDescription })
                },
                onDelete = { onDeleteScene(scene) }
            )
        }
    }
}

@Composable
private fun SceneScreenplayCard(
    scene: ScriptScene,
    isFa: Boolean,
    onDirect: () -> Unit,
    onPlayAudio: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioCardBg),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Heading Bar (Hollywood Slugline)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioBlack)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "SCENE ${scene.sceneNumber}",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Play Audio TTS Button
                    IconButton(
                        onClick = onPlayAudio,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(ChampagneGold.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Play Audio",
                            tint = ChampagneGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Launch AI Director for this scene
                    IconButton(
                        onClick = onDirect,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(CineEmerald.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = "Direct Scene",
                            tint = CineEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = IvoryMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scene Slugline
            Text(
                text = scene.heading,
                color = IvoryWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Action Description
            Text(
                text = scene.actionDescription,
                color = IvoryMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dialogues Box
            if (scene.dialogueText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioBlack.copy(alpha = 0.7f))
                        .border(1.dp, ChampagneGold.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = scene.dialogueText,
                        color = IvoryWhite,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        fontFamily = FontFamily.Serif
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Director Tags (Camera & Lighting info)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🎥 ${scene.cameraAngle} • ${scene.cameraMotion}",
                    color = ChampagneGoldLight,
                    fontSize = 10.sp
                )
                Text(
                    text = "💡 ${scene.lightingStyle.take(20)}",
                    color = IvoryMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}
