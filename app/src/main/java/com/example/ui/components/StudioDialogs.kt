package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.StudioProject
import com.example.ui.state.StudioLanguage
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioCardBorder

@Composable
fun ProjectSelectorDialog(
    projects: List<StudioProject>,
    selectedId: Long,
    language: StudioLanguage,
    onSelectProject: (Long) -> Unit,
    onOpenNewProjectDialog: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioCardBg,
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioCardBorder),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == StudioLanguage.FA) "انتخاب پروژه استودیو" else "Select Studio Project",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = IvoryMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(modifier = Modifier.height(240.dp)) {
                    items(projects) { project ->
                        val isCurrent = project.id == selectedId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCurrent) ChampagneGold.copy(alpha = 0.15f) else StudioBlack.copy(alpha = 0.6f))
                                .border(
                                    1.dp,
                                    if (isCurrent) ChampagneGold else StudioCardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    onSelectProject(project.id)
                                    onDismiss()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == StudioLanguage.FA) project.titleFa.ifBlank { project.title } else project.title,
                                    color = IvoryWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${project.genre} • ${project.format}",
                                    color = IvoryMuted,
                                    fontSize = 11.sp
                                )
                            }
                            if (isCurrent) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        onDismiss()
                        onOpenNewProjectDialog()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_project_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = StudioBlack)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (language == StudioLanguage.FA) "ساخت پروژه جدید" else "Create New Project",
                        color = StudioBlack,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun NewProjectDialog(
    language: StudioLanguage,
    onCreateProject: (title: String, titleFa: String, genre: String, format: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var titleFa by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Sci-Fi / Drama") }
    var format by remember { mutableStateOf("Cinematic Feature / سینمایی") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioCardBg,
            border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == StudioLanguage.FA) "تعریف پروژه جدید" else "New Studio Project",
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = IvoryMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = titleFa,
                    onValueChange = { titleFa = it },
                    label = { Text(if (language == StudioLanguage.FA) "عنوان فارسی پروژه" else "Persian Title") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = StudioCardBorder,
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("project_title_fa_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (language == StudioLanguage.FA) "عنوان انگلیسی پروژه" else "English Title") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = StudioCardBorder,
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("project_title_en_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text(if (language == StudioLanguage.FA) "ژانر اثر" else "Genre") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = StudioCardBorder,
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = format,
                    onValueChange = { format = it },
                    label = { Text(if (language == StudioLanguage.FA) "فرمت تولید (سینمایی، سریال، تیزر، ریلز)" else "Production Format") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = StudioCardBorder,
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        onCreateProject(title, titleFa, genre, format)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("confirm_create_project_button")
                ) {
                    Text(
                        text = if (language == StudioLanguage.FA) "ثبت و ورود به محیط استودیو" else "Create & Launch Studio",
                        color = StudioBlack,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
