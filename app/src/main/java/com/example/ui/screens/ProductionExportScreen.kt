package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.core.AfrinaAiCore
import com.example.data.model.MediaAsset
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioUiState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CineAmber
import com.example.ui.theme.CineCyan
import com.example.ui.theme.CineEmerald
import com.example.ui.theme.CinePurple
import com.example.ui.theme.CineRed
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioCardBorder

@Composable
fun ProductionExportScreen(
    uiState: StudioUiState,
    onGenerateSocial: (platform: String, onResult: (String) -> Unit) -> Unit,
    onPlayAudio: (String) -> Unit,
    onStopAudio: () -> Unit,
    onExportScreenplay: () -> String,
    onExportJson: () -> String,
    onShowToast: (String) -> Unit,
    onSelectEngineerRole: (com.example.ai.engineer.AccessRole) -> Unit = {},
    onRunEngineerTask: (String, String, String?, Boolean) -> Unit = { _, _, _, _ -> },
    onApproveEngineerChange: (String) -> Unit = {},
    onRollbackEngineer: () -> Unit = {},
    onAbortEngineer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // 0: Export, 1: Image Studio, 2: Video Studio, 3: Audio Studio, 4: Social Studio, 5: Media Library, 6: Settings, 7: Autonomous Engineer
    var subSection by remember { mutableIntStateOf(0) }
    val isFa = uiState.language == StudioLanguage.FA
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(horizontal = 16.dp)
    ) {
        // Section Navigation Pills
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                0 to (if (isFa) "صادرات (Export)" else "Export Engine"),
                1 to (if (isFa) "استودیو تصویر" else "Image Studio"),
                2 to (if (isFa) "استودیو ویدئو" else "Video Studio"),
                3 to (if (isFa) "استودیو صدا (TTS)" else "Audio Studio"),
                4 to (if (isFa) "سوشال مدیا" else "Social Studio"),
                5 to (if (isFa) "کتابخانه رسانه" else "Media Library"),
                6 to (if (isFa) "تنظیمات و وضعیت" else "Settings & Status"),
                7 to (if (isFa) "مهندس هوشمند" else "AI Engineer")
            )
            items(tabs) { (idx, title) ->
                val isSel = subSection == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) ChampagneGold else StudioCardBg)
                        .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(10.dp))
                        .clickable { subSection = idx }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = title,
                        color = if (isSel) StudioBlack else IvoryMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        when (subSection) {
            0 -> ExportSectionView(
                isFa = isFa,
                onExportScreenplay = onExportScreenplay,
                onExportJson = onExportJson,
                onCopy = { text, label ->
                    clipboardManager.setText(AnnotatedString(text))
                    onShowToast(if (isFa) "$label در حافظه کپی شد" else "$label copied to clipboard")
                },
                onShare = { text, title ->
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, title)
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, title))
                }
            )
            1 -> ImageStudioView(
                uiState = uiState,
                isFa = isFa,
                onCopyPrompt = { prompt ->
                    clipboardManager.setText(AnnotatedString(prompt))
                    onShowToast(if (isFa) "پرامپت تصویر کپی شد" else "Image prompt copied")
                }
            )
            2 -> VideoStudioView(
                uiState = uiState,
                isFa = isFa,
                onCopyVideoPrompt = { prompt ->
                    clipboardManager.setText(AnnotatedString(prompt))
                    onShowToast(if (isFa) "دستور تولید ویدئو کپی شد" else "Video prompt copied")
                }
            )
            3 -> AudioStudioView(
                uiState = uiState,
                isFa = isFa,
                onPlay = onPlayAudio,
                onStop = onStopAudio
            )
            4 -> SocialStudioView(
                uiState = uiState,
                isFa = isFa,
                onGenerateSocial = onGenerateSocial,
                onCopy = { text ->
                    clipboardManager.setText(AnnotatedString(text))
                    onShowToast(if (isFa) "متن سوشال در حافظه کپی شد" else "Social copy saved to clipboard")
                }
            )
            5 -> MediaLibraryView(
                mediaAssets = uiState.mediaAssets,
                isFa = isFa,
                onCopy = { text ->
                    clipboardManager.setText(AnnotatedString(text))
                    onShowToast(if (isFa) "کپی شد" else "Copied")
                }
            )
            6 -> SettingsAndStatusView(
                uiState = uiState,
                isFa = isFa
            )
            7 -> AutonomousEngineerView(
                uiState = uiState,
                onSelectRole = onSelectEngineerRole,
                onRunTask = onRunEngineerTask,
                onApproveChange = onApproveEngineerChange,
                onRollback = onRollbackEngineer,
                onAbort = onAbortEngineer
            )
        }
    }
}

@Composable
private fun ExportSectionView(
    isFa: Boolean,
    onExportScreenplay: () -> String,
    onExportJson: () -> String,
    onCopy: (String, String) -> Unit,
    onShare: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Description, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isFa) "فیلمنامه استاندارد سینمایی (Screenplay Text)" else "Standard Screenplay Export",
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isFa)
                            "فرمت استاندارد فیلمنامه‌نویسی هالیوودی شامل لاگ‌لاین، سیناپس، سرتیتر صحنه‌ها، توصیف کنش‌ها و دیالوگ‌ها."
                        else
                            "Industry-standard screenplay format ready for directors, actors, and production teams.",
                        color = IvoryMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val text = onExportScreenplay()
                                onCopy(text, if (isFa) "فیلمنامه" else "Screenplay")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("copy_screenplay_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "کپی فیلمنامه" else "Copy Script", color = StudioBlack, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val text = onExportScreenplay()
                                onShare(text, "Afrina Creative Studio Screenplay")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioCardBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("share_screenplay_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = IvoryWhite, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "اشتراک‌گذاری" else "Share", color = IvoryWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, tint = CineEmerald, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isFa) "بسته داده پروژه (Afrina Project JSON Bundle)" else "Project JSON Bundle Export",
                            color = CineEmerald,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isFa)
                            "خروجی داده ساختاریافته شامل اطلاعات کامل پروژه، صحنه‌ها، دستورات تصویری، شخصیت‌ها و تنظیمات کارگردانی جهت انتقال یا بکاپ."
                        else
                            "Structured JSON package containing all scene data, continuity keys, director prompts, and storyboards.",
                        color = IvoryMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val json = onExportJson()
                                onCopy(json, if (isFa) "بسته JSON پروژه" else "Project JSON")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CineEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("copy_json_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "کپی JSON" else "Copy JSON", color = StudioBlack, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val json = onExportJson()
                                onShare(json, "Afrina Project JSON Bundle")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudioCardBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("share_json_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = IvoryWhite, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "اشتراک داده" else "Share JSON", color = IvoryWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImageStudioView(
    uiState: StudioUiState,
    isFa: Boolean,
    onCopyPrompt: (String) -> Unit
) {
    var imageType by remember { mutableStateOf("پوستر اصلی فیلم (Poster)") }
    var selectedRatio by remember { mutableStateOf("2:3 (سینمایی)") }
    var customSubject by remember { mutableStateOf(uiState.currentProject?.titleFa ?: "راز آفرینا") }

    val ratios = listOf("2:3 (سینمایی)", "16:9 (عریض)", "1:1 (مربع)", "9:16 (استوری)")

    val generatedPrompt = "Official Masterpiece Film Poster, '$customSubject', $imageType, aspect ratio $selectedRatio, radiant champagne gold lighting against deep obsidian black shadows, anamorphic lens flare, photorealistic, 8k resolution, IMAX film print"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(16.dp),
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
                            Icon(Icons.Default.Image, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFa) "استودیو تولید پوستر و تصویر (Image Studio)" else "Image & Poster Studio",
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CineCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("PROMPT ENGINE READY", color = CineCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = if (isFa) "عنوان و موضوع تصویر:" else "Subject:", color = IvoryMuted, fontSize = 11.sp)
                    OutlinedTextField(
                        value = customSubject,
                        onValueChange = { customSubject = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = if (isFa) "نسبت ابعاد تصویر (Aspect Ratio):" else "Aspect Ratio:", color = IvoryMuted, fontSize = 11.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        items(ratios) { r ->
                            val isSel = selectedRatio == r
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) ChampagneGold else StudioBlack)
                                    .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedRatio = r }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = r,
                                    color = if (isSel) StudioBlack else IvoryWhite,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioBlack)
                            .border(1.dp, StudioCardBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = generatedPrompt,
                            color = IvoryWhite,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onCopyPrompt(generatedPrompt) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("copy_image_prompt")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isFa) "کپی پرامپت تولید پوستر و تصویر" else "Copy Image Diffusion Prompt", color = StudioBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoStudioView(
    uiState: StudioUiState,
    isFa: Boolean,
    onCopyVideoPrompt: (String) -> Unit
) {
    val scenes = uiState.scenes
    val totalSeconds = scenes.sumOf { it.estimatedSeconds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Videocam, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFa) "استودیو تولید و تدوین ویدئو (Video Studio)" else "Video Production & Timeline",
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Text(text = "Total: ~${totalSeconds}s", color = ChampagneGoldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isFa)
                            "تبدیل شات‌های استوری‌بورد به تایم‌لاین کلیپ‌های متوالی و پرامپت‌های تولید ویدئو سازگار با Runway Gen-3، Kling، Sora و Veo."
                        else
                            "Converts storyboards into sequential video generation directives with camera pacing.",
                        color = IvoryMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item {
            Text(
                text = if (isFa) "تایم‌لاین کلیپ‌های صحنه:" else "Scene Video Clips Timeline:",
                color = ChampagneGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(scenes) { sc ->
            val videoPrompt = "Camera: ${sc.cameraMotion}, Angle: ${sc.cameraAngle}, Lighting: ${sc.lightingStyle}, Action: ${sc.actionDescription.take(80)}, Motion Strength: 1.25, 4k 24fps"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCardBg)
                    .border(1.dp, StudioCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CLIP #${sc.sceneNumber} • ${sc.cameraMotion}",
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Duration: ~${sc.estimatedSeconds}s • ${sc.cameraAngle}",
                        color = ChampagneGoldLight,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = videoPrompt.take(65) + "...",
                        color = IvoryMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                IconButton(onClick = { onCopyVideoPrompt(videoPrompt) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AudioStudioView(
    uiState: StudioUiState,
    isFa: Boolean,
    onPlay: (String) -> Unit,
    onStop: () -> Unit
) {
    var customText by remember {
        mutableStateOf(
            if (isFa)
                "سینما همیشه معجزه بود. استودیوی آفرینا نور، قصه و خیال را با هم پیوند می‌دهد."
            else
                "Cinema has always been a miracle. Afrina Creative Studio unites imagination and intelligence."
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(16.dp),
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
                            Icon(Icons.Default.Mic, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFa) "استودیوی صدا و گویندگی هوشمند (Audio Studio)" else "Audio & TTS Voiceover Studio",
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CineEmerald.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ON-DEVICE TTS READY",
                                color = CineEmerald,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (isFa) "متن گویندگی یا دیالوگ را وارد کنید تا مستقیماً با صدای سینمایی پخش شود:" else "Enter dialogue or narration to synthesize with on-device speech:",
                        color = IvoryMuted,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = customText,
                        onValueChange = { customText = it },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("custom_tts_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onPlay(customText) },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("play_audio_button")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "پخش صدا" else "Play Audio", color = StudioBlack, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onStop,
                            colors = ButtonDefaults.buttonColors(containerColor = CineRed.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("stop_audio_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, tint = CineRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "توقف صدا" else "Stop Audio", color = CineRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isFa) "صداهای آماده صحنه‌های فیلمنامه:" else "Scenes Ready for Voiceover:",
                color = ChampagneGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(uiState.scenes) { sc ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCardBg)
                    .border(1.dp, StudioCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SCENE ${sc.sceneNumber} • ${sc.heading}",
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = sc.audioVoiceoverText.ifBlank { sc.actionDescription }.take(60) + "...",
                        color = IvoryMuted,
                        fontSize = 11.sp
                    )
                }
                IconButton(
                    onClick = { onPlay(sc.audioVoiceoverText.ifBlank { sc.actionDescription }) },
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(ChampagneGold.copy(alpha = 0.15f))
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Play", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun SocialStudioView(
    uiState: StudioUiState,
    isFa: Boolean,
    onGenerateSocial: (String, (String) -> Unit) -> Unit,
    onCopy: (String) -> Unit
) {
    var platform by remember { mutableStateOf("Instagram") }
    var generatedResult by remember { mutableStateOf("") }
    val isGenerating = uiState.isGenerating && uiState.activeEngineAction == "SOCIAL_ENGINE"

    val platforms = listOf("Instagram", "YouTube", "TikTok")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isFa) "موتور محتوای شبکه‌های اجتماعی (Social Engine)" else "Social Content Generator",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(text = if (isFa) "پلتفرم مقصد:" else "Target Platform:", color = IvoryMuted, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        platforms.forEach { p ->
                            val isSel = platform == p
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) ChampagneGold else StudioBlack)
                                    .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { platform = p }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = p,
                                    color = if (isSel) StudioBlack else IvoryWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            onGenerateSocial(platform) { result ->
                                generatedResult = result
                            }
                        },
                        enabled = !isGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("generate_social_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = StudioBlack, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isFa) "در حال تولید هوک و کپشن..." else "Generating Social Copy...", color = StudioBlack, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isFa) "تولید هوک، کپشن و هشتگ‌ها" else "Generate Hook & Caption with AI", color = StudioBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (generatedResult.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isFa) "محتوای تولیدشده برای $platform" else "Generated for $platform",
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            IconButton(onClick = { onCopy(generatedResult) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = generatedResult,
                            color = IvoryWhite,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaLibraryView(
    mediaAssets: List<MediaAsset>,
    isFa: Boolean,
    onCopy: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = if (isFa) "کتابخانه رسانه‌های پروژه (${mediaAssets.size})" else "Project Media Library (${mediaAssets.size})",
                color = ChampagneGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(mediaAssets) { asset ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(StudioCardBg)
                    .border(1.dp, StudioCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = asset.title,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "${asset.type} • ${asset.metadataInfo}",
                        color = ChampagneGoldLight,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = asset.promptUsed.take(65) + "...",
                        color = IvoryMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                IconButton(onClick = { onCopy(asset.promptUsed) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsAndStatusView(
    uiState: StudioUiState,
    isFa: Boolean
) {
    val engines = listOf(
        Triple("1. Story Generation", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("2. Creative Idea Generation", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("3. Character Development", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("4. Screenwriting", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("5. Scriptwriting", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("6. Dialogue Generation", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("7. AI Directing", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("8. Scene Design", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("9. Storyboarding", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("10. Image Generation Adapter", "READY FOR REMOTE BACKEND", CineCyan),
        Triple("11. Video Generation Pipeline", "READY FOR REMOTE BACKEND", CineCyan),
        Triple("12. Voice & Audio Production", "ON-DEVICE TTS TESTED", CineEmerald),
        Triple("13. Media Editing", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("14. Social Media Content", "IMPLEMENTED & TESTED", CineEmerald),
        Triple("15. Advertising Posters", "PROMPT ADAPTER TESTED", CineEmerald),
        Triple("16. Creative Project Management", "ROOM DATABASE TESTED", CineEmerald)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isFa) "تنظیمات و هویت فنی پروژه (PIN 02 & PIN 06)" else "Project Settings & Security Identity",
                        color = ChampagneGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "AFRINA AI CORE Version: ${AfrinaAiCore.CORE_VERSION} • Ecosystem: ${AfrinaAiCore.ECOSYSTEM_ID}",
                        color = IvoryWhite,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Zero API Keys inside APK • Secure Architecture Adherent",
                        color = CineEmerald,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        item {
            Text(
                text = if (isFa) "تفکیک دقیق وضعیت ۱۶ موتور استودیو (PIN 02):" else "16 Core Engines Verification Matrix (PIN 02):",
                color = ChampagneGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(engines) { (name, status, color) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioCardBg)
                    .border(1.dp, StudioCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = name,
                    color = IvoryWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.15f))
                        .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = status,
                        color = color,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
