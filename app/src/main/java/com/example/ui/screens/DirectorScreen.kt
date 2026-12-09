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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Movie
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScriptScene
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioUiState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CineEmerald
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioCardBorder

@Composable
fun DirectorScreen(
    uiState: StudioUiState,
    onDirectScene: (ScriptScene) -> Unit,
    onSaveScene: (ScriptScene) -> Unit,
    onPlayAudio: (String) -> Unit,
    onBreakSceneIntoShots: (ScriptScene) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isFa = uiState.language == StudioLanguage.FA
    val scenes = uiState.scenes
    var selectedSceneId by remember(uiState.selectedScene?.id, scenes.firstOrNull()?.id) {
        mutableStateOf(uiState.selectedScene?.id ?: scenes.firstOrNull()?.id ?: 0L)
    }

    val activeScene = scenes.firstOrNull { it.id == selectedSceneId } ?: scenes.firstOrNull()
    val clipboardManager = LocalClipboardManager.current
    val isGenerating = uiState.isGenerating && uiState.activeEngineAction == "DIRECTOR_ENGINE"

    val cameraAnglePresets = listOf(
        "Low-Angle Hero Shot", "Dutch Angle (Tension)", "Extreme Close-Up",
        "Wide Establishing 24mm", "Over the Shoulder (OTS)", "Drone Top-Down 90°"
    )
    val cameraMotionPresets = listOf(
        "Slow Inward Dolly", "Steadicam Tracking Orbit", "Handheld Organic Jitter",
        "Whip Pan & Zoom", "Static Fixed Tripod", "Crane Downward Sweep"
    )
    val lightingPresets = listOf(
        "Chiaroscuro Noir & Gold", "Volumetric Cyberpunk Neon", "Warm Golden Hour Rim",
        "Cold Clinical Fluorescent", "Natural Moonlight Diffuse"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Scene Selector Carousel
        item {
            Column {
                Text(
                    text = if (isFa) "انتخاب صحنه جهت کارگردانی و تقطیع:" else "Select Scene to Direct:",
                    color = IvoryMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(scenes) { sc ->
                        val isSel = sc.id == activeScene?.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) ChampagneGold else StudioCardBg)
                                .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(10.dp))
                                .clickable { selectedSceneId = sc.id }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "SCENE ${sc.sceneNumber}",
                                color = if (isSel) StudioBlack else IvoryWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        if (activeScene != null) {
            // Scene Context Header
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeScene.heading,
                                color = IvoryWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            IconButton(
                                onClick = { onPlayAudio(activeScene.audioVoiceoverText.ifBlank { activeScene.actionDescription }) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Play", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = activeScene.actionDescription,
                            color = IvoryMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // AI Direct Action Button
                        Button(
                            onClick = { onDirectScene(activeScene) },
                            enabled = !isGenerating,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("ai_direct_button")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(color = StudioBlack, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isFa) "کارگردان هوشمند در حال تقطیع نما..." else "AI Director analyzing scene...", color = StudioBlack, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isFa) "کارگردانی هوشمند صحنه با AFRINA AI CORE" else "Direct Scene with AFRINA AI CORE", color = StudioBlack, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { onBreakSceneIntoShots(activeScene) },
                            colors = ButtonDefaults.buttonColors(containerColor = CineEmerald.copy(alpha = 0.2f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CineEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("break_shots_button")
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = CineEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "تقطیع صحنه به شات‌های تولید (Break into Shots)" else "Break into Storyboard Shots", color = CineEmerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Camera Angle Presets & Interactive Directing
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isFa) "زاویه و حرکت دوربین (Camera Angle & Motion)" else "Camera Setup & Motion",
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(text = if (isFa) "زاویه دوربین:" else "Angle:", color = IvoryMuted, fontSize = 11.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                            items(cameraAnglePresets) { angle ->
                                val isSel = activeScene.cameraAngle == angle
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) ChampagneGold else StudioBlack)
                                        .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                        .clickable { onSaveScene(activeScene.copy(cameraAngle = angle)) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = angle,
                                        color = if (isSel) StudioBlack else IvoryMuted,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = if (isFa) "حرکت دوربین:" else "Motion:", color = IvoryMuted, fontSize = 11.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                            items(cameraMotionPresets) { motion ->
                                val isSel = activeScene.cameraMotion == motion
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) ChampagneGold else StudioBlack)
                                        .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                        .clickable { onSaveScene(activeScene.copy(cameraMotion = motion)) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = motion,
                                        color = if (isSel) StudioBlack else IvoryMuted,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = if (isFa) "نورپردازی و اتمسفر:" else "Lighting & Atmosphere:", color = IvoryMuted, fontSize = 11.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                            items(lightingPresets) { light ->
                                val isSel = activeScene.lightingStyle == light
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) ChampagneGold else StudioBlack)
                                        .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                        .clickable { onSaveScene(activeScene.copy(lightingStyle = light)) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = light,
                                        color = if (isSel) StudioBlack else IvoryMuted,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Visual Prompt for Image / Video Production Engine
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Movie, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFa) "پرامپت تخصصی تولید تصویر/ویدئو (Visual Prompt)" else "AI Production Prompt",
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(activeScene.visualPrompt))
                                },
                                modifier = Modifier.size(28.dp).testTag("copy_prompt_button")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Prompt", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioBlack.copy(alpha = 0.8f))
                                .border(1.dp, StudioCardBorder, RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = activeScene.visualPrompt.ifBlank {
                                    "Cinematic shot, ${activeScene.cameraAngle}, ${activeScene.lightingStyle}, ${activeScene.actionDescription.take(80)}, 35mm film grain, 8k resolution, Masterpiece"
                                },
                                color = IvoryWhite,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎧 ${activeScene.audioSfxNotes}",
                                color = IvoryMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(activeScene.visualPrompt))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(if (isFa) "کپی دستور تصویری" else "Copy Visual Prompt", color = ChampagneGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
