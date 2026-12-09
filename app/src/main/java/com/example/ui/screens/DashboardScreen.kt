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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudioProject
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
fun DashboardScreen(
    uiState: StudioUiState,
    onNavigateTab: (StudioTab) -> Unit,
    onOpenNewProject: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onPlayAudio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val project = uiState.currentProject
    val lang = uiState.language
    val isFa = lang == StudioLanguage.FA

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Project Card
        item {
            HeroProjectBanner(
                project = project,
                isFa = isFa,
                scenesCount = uiState.scenes.size,
                charsCount = uiState.characters.size,
                onStartDirecting = { onNavigateTab(StudioTab.DIRECTOR) }
            )
        }

        // Metrics Grid (Scenes, Characters, Storyboard Shots, Assets)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricItem(
                    title = if (isFa) "صحنه‌ها" else "Scenes",
                    value = "${uiState.scenes.size}",
                    subtitle = if (isFa) "فیلمنامه کامل" else "Screenplay",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    title = if (isFa) "شخصیت‌ها" else "Characters",
                    value = "${uiState.characters.size}",
                    subtitle = if (isFa) "هویت پایدار" else "Continuity",
                    modifier = Modifier.weight(1f)
                )
                MetricItem(
                    title = if (isFa) "شات‌های استوری" else "Storyboards",
                    value = "${uiState.scenes.count { it.isStoryboarded }}",
                    subtitle = if (isFa) "آماده تولید" else "Framed",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Core Studio Engines Section Title
        item {
            Text(
                text = if (isFa) "موتورهای خلاقیت و هوش مصنوعی" else "Core Creative Studio Engines",
                color = ChampagneGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Engine Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EngineCard(
                        title = if (isFa) "موتور داستان و ایده" else "Story Engine",
                        desc = if (isFa) "طراحی جهان، لاگ‌لاین و تم داستانی" else "Worldbuilding & Logline",
                        icon = Icons.Default.AutoAwesome,
                        tag = "engine_story",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(StudioTab.STORY_SCRIPT) }
                    )
                    EngineCard(
                        title = if (isFa) "موتور سناریونویسی" else "Script Engine",
                        desc = if (isFa) "نگارش فیلمنامه و دیالوگ استاندارد" else "Screenplay & Dialogue",
                        icon = Icons.Default.Description,
                        tag = "engine_script",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(StudioTab.STORY_SCRIPT) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EngineCard(
                        title = if (isFa) "کارگردان هوشمند" else "AI Director",
                        desc = if (isFa) "زاویه، حرکت دوربین و نورپردازی" else "Cinematography & Lighting",
                        icon = Icons.Default.Videocam,
                        tag = "engine_director",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(StudioTab.DIRECTOR) }
                    )
                    EngineCard(
                        title = if (isFa) "موتور استوری‌بورد" else "Storyboard Engine",
                        desc = if (isFa) "ترتیب شات‌ها و پرامپت تصویری" else "Visual Shot Sequencing",
                        icon = Icons.Default.ViewCarousel,
                        tag = "engine_storyboard",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(StudioTab.STORYBOARD) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EngineCard(
                        title = if (isFa) "خلق و مدیریت شخصیت" else "Character Engine",
                        desc = if (isFa) "ظاهر، لباس و ثبات در تصاویر" else "Continuity & Archetypes",
                        icon = Icons.Default.Group,
                        tag = "engine_character",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(StudioTab.CHARACTERS) }
                    )
                    EngineCard(
                        title = if (isFa) "موتور رسانه و خروجی" else "Media & Export",
                        desc = if (isFa) "صدا، ویدئو، سوشال و صادرات" else "Audio TTS, Video & Export",
                        icon = Icons.Default.FileUpload,
                        tag = "engine_export",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(StudioTab.PRODUCTION_EXPORT) }
                    )
                }
            }
        }

        // Active AI Engine Switcher & Provider Architecture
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
                            text = if (isFa) "ارائه‌دهنده هوش مصنوعی (AI Provider)" else "Active AI Model Provider",
                            color = ChampagneGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CineEmerald)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isFa) "آماده به کار" else "Online & Ready",
                                color = CineEmerald,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    uiState.availableProviders.forEach { provider ->
                        val isSelected = provider.id == uiState.activeProviderId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ChampagneGold.copy(alpha = 0.12f) else StudioBlack.copy(alpha = 0.5f))
                                .border(
                                    1.dp,
                                    if (isSelected) ChampagneGold else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectProvider(provider.id) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (provider.id.contains("gemini")) Icons.Default.CloudDone else Icons.Default.Memory,
                                    contentDescription = null,
                                    tint = if (isSelected) ChampagneGold else IvoryMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isFa) provider.displayNameFa else provider.displayName,
                                        color = IvoryWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (isFa) provider.descriptionFa else provider.description,
                                        color = IvoryMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ChampagneGold)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isFa) "فعال" else "ACTIVE",
                                        color = StudioBlack,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroProjectBanner(
    project: StudioProject?,
    isFa: Boolean,
    scenesCount: Int,
    charsCount: Int,
    onStartDirecting: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF1E212B),
                        Color(0xFF14161E),
                        StudioBlack
                    )
                )
            )
            .border(
                1.5.dp,
                Brush.linearGradient(
                    listOf(ChampagneGoldLight, ChampagneGold, Color.Transparent)
                ),
                RoundedCornerShape(18.dp)
            )
            .padding(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(ChampagneGold.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = project?.format ?: "Cinematic Production",
                        color = ChampagneGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = project?.genre ?: "Sci-Fi",
                    color = IvoryMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isFa) project?.titleFa?.ifBlank { project.title }.orEmpty() else project?.title.orEmpty(),
                color = IvoryWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = project?.logline?.ifBlank {
                    if (isFa) "در انتظار پردازش ایده و داستان توسط موتور خلاقیت آفرینا..."
                    else "Ready for Story Engine narrative synthesis..."
                }.orEmpty(),
                color = IvoryMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isFa) "وضعیت: ${project?.status ?: "در حال سناریونویسی"}" else "Status: ${project?.status ?: "Scripting"}",
                    color = ChampagneGoldLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Button(
                    onClick = onStartDirecting,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("start_directing_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = StudioBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFa) "ورود به اتاق کارگردانی" else "Launch Director Suite",
                        color = StudioBlack,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricItem(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioCardBg),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = ChampagneGold,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = title,
                color = IvoryWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = IvoryMuted,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun EngineCard(
    title: String,
    desc: String,
    icon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioCardBg),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
        modifier = modifier
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ChampagneGold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = IvoryWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = IvoryMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                maxLines = 2
            )
        }
    }
}
