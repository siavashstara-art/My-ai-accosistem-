package com.example.ui.state

import com.example.ai.AiProvider
import com.example.data.model.MediaAsset
import com.example.data.model.ScriptScene
import com.example.data.model.StoryCharacter
import com.example.data.model.StudioProject

enum class StudioLanguage {
    FA, EN
}

enum class StudioTab(val labelEn: String, val labelFa: String) {
    DASHBOARD("Dashboard", "داشبورد"),
    STORY_SCRIPT("Story & Script", "داستان و سناریو"),
    DIRECTOR("AI Director", "کارگردان هوشمند"),
    STORYBOARD("Storyboard", "استوری‌بورد"),
    CHARACTERS("Characters", "شخصیت‌ها"),
    PRODUCTION_EXPORT("Media & Export", "رسانه و خروجی")
}

data class StudioUiState(
    val language: StudioLanguage = StudioLanguage.FA,
    val activeTab: StudioTab = StudioTab.DASHBOARD,
    val selectedProjectId: Long = 1L,
    val projects: List<StudioProject> = emptyList(),
    val currentProject: StudioProject? = null,
    val scenes: List<ScriptScene> = emptyList(),
    val characters: List<StoryCharacter> = emptyList(),
    val mediaAssets: List<MediaAsset> = emptyList(),
    val shots: List<com.example.data.model.StoryboardShot> = emptyList(),
    val mediaJobs: List<com.example.data.model.MediaJob> = emptyList(),
    val selectedScene: ScriptScene? = null,
    val selectedCharacter: StoryCharacter? = null,
    val isGenerating: Boolean = false,
    val activeEngineAction: String? = null,
    val notificationMessage: String? = null,
    val activeProviderId: String = "afrina_local_engine",
    val availableProviders: List<AiProvider> = emptyList(),
    val engineerRole: com.example.ai.engineer.AccessRole = com.example.ai.engineer.AccessRole.MASTER,
    val engineerReport: com.example.ai.engineer.EngineeringReport? = null,
    val engineerAuditLogs: List<com.example.ai.engineer.AuditLogEntry> = emptyList(),
    val engineerVersions: List<com.example.ai.engineer.VersionSnapshot> = emptyList()
)
