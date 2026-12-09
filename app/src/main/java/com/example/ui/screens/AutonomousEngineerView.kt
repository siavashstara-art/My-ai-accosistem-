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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.engineer.AccessRole
import com.example.ai.engineer.CycleStage
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioUiState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CineAmber
import com.example.ui.theme.CineCyan
import com.example.ui.theme.CineEmerald
import com.example.ui.theme.CineRed
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioCardBg
import com.example.ui.theme.StudioCardBorder

@Composable
fun AutonomousEngineerView(
    uiState: StudioUiState,
    onSelectRole: (AccessRole) -> Unit,
    onRunTask: (path: String, prompt: String, injectedCode: String?, isCore: Boolean) -> Unit,
    onApproveChange: (requestId: String) -> Unit,
    onRollback: () -> Unit,
    onAbort: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isFa = uiState.language == StudioLanguage.FA
    var targetPath by remember { mutableStateOf("app/src/main/java/com/example/sandbox/SmartFilterModule.kt") }
    var prompt by remember { mutableStateOf("Generate Kotlin sandbox helper module") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Role & Access Control Policy Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFa) "مهندس نرم‌افزار هوشمند آفرینا (AFRINA AI CORE)" else "AFRINA Autonomous Software Engineer",
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isFa) "سطح دسترسی سرورمحور (MASTER / CLONE / DEVELOPER):" else "Server-Enforced Access Role:",
                        color = IvoryMuted,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AccessRole.entries.forEach { role ->
                            val isSel = uiState.engineerRole == role
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) ChampagneGold else StudioBlack)
                                    .border(1.dp, if (isSel) ChampagneGold else StudioCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { onSelectRole(role) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = role.name,
                                    color = if (isSel) StudioBlack else IvoryWhite,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = targetPath,
                        onValueChange = { targetPath = it },
                        label = { Text(if (isFa) "مسیر ماژول هدف" else "Target Module Path") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("engineer_target_path")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = { Text(if (isFa) "دستور مهندسی / ارتقا" else "Engineering Prompt") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = StudioCardBorder,
                            focusedTextColor = IvoryWhite,
                            unfocusedTextColor = IvoryWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("engineer_prompt_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onRunTask(targetPath, prompt, null, false) },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("run_engineer_button")
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isFa) "تولید و تست در Sandbox" else "Run Sandbox Cycle", color = StudioBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onAbort,
                            colors = ButtonDefaults.buttonColors(containerColor = CineRed.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("abort_engineer_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Abort", tint = CineRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isFa) "توقف فوری" else "Abort", color = CineRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Report Card
        uiState.engineerReport?.let { report ->
            item {
                val stageColor = when (report.finalStage) {
                    CycleStage.VERSION -> CineEmerald
                    CycleStage.APPROVAL -> CineAmber
                    CycleStage.REJECTED, CycleStage.ABORTED -> CineRed
                    else -> CineCyan
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = StudioCardBg),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, stageColor.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Stage: ${report.finalStage.name}",
                                color = stageColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "BugsFixed=${report.autoFixApplied} | Versions=${uiState.engineerVersions.size}",
                                color = IvoryMuted,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = report.summary, color = IvoryWhite, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = report.stagesExecuted.joinToString(" → ") { it.name },
                            color = ChampagneGoldLight,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        if (report.requiresAdminApproval) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { onApproveChange(report.requestId) },
                                colors = ButtonDefaults.buttonColors(containerColor = CineEmerald),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("approve_engineer_button")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = StudioBlack, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isFa) "تأیید مدیر و ثبت نسخه (Apply & Version)" else "Admin Approve & Commit Version", color = StudioBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        if (uiState.engineerVersions.size >= 2) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onRollback,
                                colors = ButtonDefaults.buttonColors(containerColor = StudioCardBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("rollback_engineer_button")
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = IvoryWhite, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isFa) "بازگشت به آخرین نسخه سالم (Rollback)" else "Rollback to Previous Version", color = IvoryWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Audit Logs
        if (uiState.engineerAuditLogs.isNotEmpty()) {
            item {
                Text(
                    text = if (isFa) "تاریخچه عملیات و ممیزی امنیتی (Audit Log):" else "Engineering Audit Trail:",
                    color = ChampagneGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            items(uiState.engineerAuditLogs.take(10)) { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioCardBg)
                        .border(1.dp, StudioCardBorder, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "[${log.actorRole.name}] ${log.stage.name} • ${log.action}",
                            color = if (log.success) ChampagneGoldLight else CineRed,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = log.details, color = IvoryMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
