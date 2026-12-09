package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CropOriginal
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
fun StoryboardScreen(
    uiState: StudioUiState,
    onNavigateToDirector: (ScriptScene) -> Unit,
    onPlayAudio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFa = uiState.language == StudioLanguage.FA
    val scenes = uiState.scenes
    val clipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isFa) "موتور استوری‌بورد (Storyboard Engine)" else "Storyboard Sequence",
                        color = ChampagneGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isFa) "شات‌های بصری، کادربندی ۱۶:۹ سینمایی و پرامپت تولید نما" else "Visual frames, 16:9 cinematic framing & prompts",
                        color = IvoryMuted,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CineEmerald.copy(alpha = 0.2f))
                        .border(1.dp, CineEmerald, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isFa) "${scenes.size} شات متوالی" else "${scenes.size} Sequential Shots",
                        color = CineEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        items(scenes) { scene ->
            StoryboardFrameCard(
                scene = scene,
                isFa = isFa,
                onDirect = { onNavigateToDirector(scene) },
                onPlayAudio = {
                    onPlayAudio(scene.audioVoiceoverText.ifBlank { scene.actionDescription })
                },
                onCopyPrompt = {
                    clipboardManager.setText(AnnotatedString(scene.visualPrompt))
                }
            )
        }
    }
}

@Composable
private fun StoryboardFrameCard(
    scene: ScriptScene,
    isFa: Boolean,
    onDirect: () -> Unit,
    onPlayAudio: () -> Unit,
    onCopyPrompt: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioCardBg),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Info: Shot Index & Duration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioBlack)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "SHOT #${scene.sceneNumber}",
                            color = ChampagneGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "⏱ ~${scene.estimatedSeconds}s",
                        color = IvoryMuted,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlayAudio, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Play", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDirect, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Videocam, contentDescription = "Direct", tint = CineEmerald, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 16:9 Cinematic Camera Viewfinder Visual Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioBlack)
                    .border(1.dp, ChampagneGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Rule of thirds & anamorphic crosshair grid overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val gridColor = Color(0x33E5C158)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)

                    // Vertical rule of thirds
                    drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), 1f, pathEffect = dashEffect)
                    drawLine(gridColor, Offset(2 * w / 3f, 0f), Offset(2 * w / 3f, h), 1f, pathEffect = dashEffect)

                    // Horizontal rule of thirds
                    drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), 1f, pathEffect = dashEffect)
                    drawLine(gridColor, Offset(0f, 2 * h / 3f), Offset(w, 2 * h / 3f), 1f, pathEffect = dashEffect)

                    // Center crosshair
                    val center = Offset(w / 2f, h / 2f)
                    drawLine(Color(0x88E5C158), Offset(center.x - 16f, center.y), Offset(center.x + 16f, center.y), 1.5f)
                    drawLine(Color(0x88E5C158), Offset(center.x, center.y - 16f), Offset(center.x, center.y + 16f), 1.5f)
                }

                // Viewfinder Watermarks & Specs
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "● REC [AFRINA 4K RAW]",
                            color = Color(0xFFEF4444),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "24 FPS • 1/48 • ISO 800",
                            color = ChampagneGoldLight,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Center visual indicator
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = scene.cameraAngle,
                            color = IvoryWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = scene.cameraMotion,
                            color = ChampagneGold,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ANAMORPHIC 2.39:1",
                            color = IvoryMuted,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = scene.lightingStyle.take(22),
                            color = IvoryMuted,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action / Storyboard Note
            Text(
                text = scene.actionDescription,
                color = IvoryWhite,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Visual Prompt Box with One-Tap Copy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(StudioBlack)
                    .border(1.dp, StudioCardBorder, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Prompt: ${scene.visualPrompt.take(65)}...",
                    color = IvoryMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onCopyPrompt, modifier = Modifier.size(26.dp).testTag("copy_storyboard_prompt")) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ChampagneGold, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}
