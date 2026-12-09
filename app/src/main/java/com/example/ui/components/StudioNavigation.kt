package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ViewCarousel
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
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioTab
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioCardBorder

@Composable
fun StudioBottomBar(
    currentTab: StudioTab,
    language: StudioLanguage,
    onTabSelected: (StudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        StudioBlack.copy(alpha = 0.95f),
                        StudioBlack
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(StudioCardBorder, Color.Transparent)),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            )
            .navigationBarsPadding()
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioTabItem(
                icon = Icons.Default.Dashboard,
                label = if (language == StudioLanguage.FA) StudioTab.DASHBOARD.labelFa else StudioTab.DASHBOARD.labelEn,
                isSelected = currentTab == StudioTab.DASHBOARD,
                testTag = "nav_dashboard",
                onClick = { onTabSelected(StudioTab.DASHBOARD) }
            )
            StudioTabItem(
                icon = Icons.Default.Description,
                label = if (language == StudioLanguage.FA) StudioTab.STORY_SCRIPT.labelFa else StudioTab.STORY_SCRIPT.labelEn,
                isSelected = currentTab == StudioTab.STORY_SCRIPT,
                testTag = "nav_script",
                onClick = { onTabSelected(StudioTab.STORY_SCRIPT) }
            )
            StudioTabItem(
                icon = Icons.Default.Videocam,
                label = if (language == StudioLanguage.FA) StudioTab.DIRECTOR.labelFa else StudioTab.DIRECTOR.labelEn,
                isSelected = currentTab == StudioTab.DIRECTOR,
                testTag = "nav_director",
                onClick = { onTabSelected(StudioTab.DIRECTOR) }
            )
            StudioTabItem(
                icon = Icons.Default.ViewCarousel,
                label = if (language == StudioLanguage.FA) StudioTab.STORYBOARD.labelFa else StudioTab.STORYBOARD.labelEn,
                isSelected = currentTab == StudioTab.STORYBOARD,
                testTag = "nav_storyboard",
                onClick = { onTabSelected(StudioTab.STORYBOARD) }
            )
            StudioTabItem(
                icon = Icons.Default.Group,
                label = if (language == StudioLanguage.FA) StudioTab.CHARACTERS.labelFa else StudioTab.CHARACTERS.labelEn,
                isSelected = currentTab == StudioTab.CHARACTERS,
                testTag = "nav_characters",
                onClick = { onTabSelected(StudioTab.CHARACTERS) }
            )
            StudioTabItem(
                icon = Icons.Default.FileUpload,
                label = if (language == StudioLanguage.FA) StudioTab.PRODUCTION_EXPORT.labelFa else StudioTab.PRODUCTION_EXPORT.labelEn,
                isSelected = currentTab == StudioTab.PRODUCTION_EXPORT,
                testTag = "nav_export",
                onClick = { onTabSelected(StudioTab.PRODUCTION_EXPORT) }
            )
        }
    }
}

@Composable
private fun StudioTabItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) ChampagneGold.copy(alpha = 0.15f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) ChampagneGold else IvoryMuted,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            color = if (isSelected) ChampagneGold else IvoryMuted,
            fontSize = 9.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
