package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiProviderManager
import com.example.ai.model.CharacterPrompt
import com.example.ai.model.DirectorPrompt
import com.example.ai.model.ScriptPrompt
import com.example.ai.model.SocialPrompt
import com.example.ai.model.StoryPrompt
import com.example.ai.model.VisualPromptRequest
import com.example.data.model.MediaAsset
import com.example.data.model.ScriptScene
import com.example.data.model.StoryCharacter
import com.example.data.model.StudioProject
import com.example.data.repository.StudioRepository
import com.example.media.StudioTtsManager
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioTab
import com.example.ui.state.StudioUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.data.model.StoryboardShot
import com.example.media.MediaFileManager
import com.example.media.VideoEngine
import java.io.File

class StudioViewModel(
    private val repository: StudioRepository,
    private val aiProviderManager: AiProviderManager,
    private val ttsManager: StudioTtsManager,
    private val mediaFileManager: MediaFileManager,
    private val videoEngine: VideoEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StudioUiState(
            availableProviders = aiProviderManager.availableProviders,
            activeProviderId = aiProviderManager.currentProvider.value.id
        )
    )
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    val isSpeaking = ttsManager.isSpeaking

    init {
        // Observe projects
        viewModelScope.launch {
            repository.allProjects.collectLatest { list ->
                _uiState.update { current ->
                    val selected = if (list.any { it.id == current.selectedProjectId }) {
                        current.selectedProjectId
                    } else {
                        list.firstOrNull()?.id ?: 1L
                    }
                    val proj = list.firstOrNull { it.id == selected }
                    current.copy(
                        projects = list,
                        selectedProjectId = selected,
                        currentProject = proj
                    )
                }
            }
        }

        // Observe scenes & characters & media for current project
        viewModelScope.launch {
            _uiState.collectLatest { state ->
                val projId = state.selectedProjectId
                repository.getScenesForProject(projId).collectLatest { sceneList ->
                    _uiState.update { it.copy(scenes = sceneList) }
                }
            }
        }

        viewModelScope.launch {
            _uiState.collectLatest { state ->
                val projId = state.selectedProjectId
                repository.getCharactersForProject(projId).collectLatest { charList ->
                    _uiState.update { it.copy(characters = charList) }
                }
            }
        }

        viewModelScope.launch {
            _uiState.collectLatest { state ->
                val projId = state.selectedProjectId
                repository.getAssetsForProject(projId).collectLatest { assetList ->
                    _uiState.update { it.copy(mediaAssets = assetList) }
                }
            }
        }

        viewModelScope.launch {
            _uiState.collectLatest { state ->
                val projId = state.selectedProjectId
                repository.getShotsForProject(projId).collectLatest { shotList ->
                    _uiState.update { it.copy(shots = shotList) }
                }
            }
        }

        viewModelScope.launch {
            _uiState.collectLatest { state ->
                val projId = state.selectedProjectId
                repository.getJobsForProject(projId).collectLatest { jobList ->
                    _uiState.update { it.copy(mediaJobs = jobList) }
                }
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleLanguage() {
        _uiState.update {
            it.copy(
                language = if (it.language == StudioLanguage.FA) StudioLanguage.EN else StudioLanguage.FA
            )
        }
    }

    fun selectProject(projectId: Long) {
        val proj = _uiState.value.projects.firstOrNull { it.id == projectId }
        _uiState.update {
            it.copy(
                selectedProjectId = projectId,
                currentProject = proj,
                selectedScene = null,
                selectedCharacter = null
            )
        }
    }

    fun createNewProject(title: String, titleFa: String, genre: String, format: String) {
        viewModelScope.launch {
            val newProject = StudioProject(
                title = title.ifBlank { "New Afrina Masterpiece" },
                titleFa = titleFa.ifBlank { "شاهکار جدید آفرینا" },
                genre = genre.ifBlank { "Sci-Fi / Drama" },
                format = format.ifBlank { "Cinema / سینمایی" },
                logline = "",
                synopsis = ""
            )
            val newId = repository.createProject(newProject)
            selectProject(newId)
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "پروژه جدید با موفقیت ایجاد شد" else "New project created")
        }
    }

    fun updateProjectDetails(title: String, logline: String, synopsis: String, worldBuilding: String) {
        viewModelScope.launch {
            val current = _uiState.value.currentProject ?: return@launch
            val updated = current.copy(
                title = title,
                logline = logline,
                synopsis = synopsis,
                worldBuilding = worldBuilding,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateProject(updated)
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "اطلاعات پروژه به‌روز شد" else "Project details updated")
        }
    }

    fun selectScene(scene: ScriptScene?) {
        _uiState.update { it.copy(selectedScene = scene) }
    }

    fun selectCharacter(character: StoryCharacter?) {
        _uiState.update { it.copy(selectedCharacter = character) }
    }

    fun selectProvider(providerId: String) {
        aiProviderManager.selectProvider(providerId)
        _uiState.update {
            it.copy(activeProviderId = providerId)
        }
        showNotification(if (_uiState.value.language == StudioLanguage.FA) "موتور هوش مصنوعی تغییر کرد" else "AI Provider switched")
    }

    // AI STORY ENGINE
    fun generateAiStory(titleOrTopic: String, genre: String, tone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, activeEngineAction = "STORY_ENGINE") }
            val lang = if (_uiState.value.language == StudioLanguage.FA) "fa" else "en"
            val prompt = StoryPrompt(
                titleOrTopic = titleOrTopic,
                genre = genre,
                tone = tone,
                language = lang
            )
            val result = aiProviderManager.currentProvider.value.generateStory(prompt)
            result.onSuccess { story ->
                val current = _uiState.value.currentProject
                if (current != null) {
                    val updated = current.copy(
                        title = titleOrTopic.ifBlank { current.title },
                        logline = story.logline,
                        synopsis = story.synopsis,
                        worldBuilding = story.worldBuilding,
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.updateProject(updated)
                }
                showNotification(if (_uiState.value.language == StudioLanguage.FA) "ایده و سناریو با هوش مصنوعی آفرینا تولید شد" else "Story generated by AI Engine")
            }.onFailure {
                showNotification("Error: ${it.localizedMessage}")
            }
            _uiState.update { it.copy(isGenerating = false, activeEngineAction = null) }
        }
    }

    // AI SCRIPT ENGINE
    fun generateAiScriptScene(heading: String, dramaticGoal: String) {
        viewModelScope.launch {
            val proj = _uiState.value.currentProject ?: return@launch
            _uiState.update { it.copy(isGenerating = true, activeEngineAction = "SCRIPT_ENGINE") }
            val lang = if (_uiState.value.language == StudioLanguage.FA) "fa" else "en"
            val chars = _uiState.value.characters.map { it.nameFa }
            val prompt = ScriptPrompt(
                sceneHeading = heading,
                context = proj.synopsis,
                characters = chars,
                dramaticGoal = dramaticGoal,
                language = lang
            )
            val result = aiProviderManager.currentProvider.value.generateScript(prompt)
            result.onSuccess { script ->
                val newSceneNum = (_uiState.value.scenes.maxOfOrNull { it.sceneNumber } ?: 0) + 1
                val newScene = ScriptScene(
                    projectId = proj.id,
                    sceneNumber = newSceneNum,
                    heading = script.heading,
                    actionDescription = script.actionLines,
                    dialogueText = script.dialogues,
                    charactersInvolved = chars.joinToString(", "),
                    audioVoiceoverText = script.dialogues.lines().filter { !it.contains(":") }.joinToString(" ")
                )
                repository.insertScene(newScene)
                showNotification(if (_uiState.value.language == StudioLanguage.FA) "صحنه جدید سناریو تولید و ذخیره شد" else "New scene scripted and saved")
            }.onFailure {
                showNotification("Error: ${it.localizedMessage}")
            }
            _uiState.update { it.copy(isGenerating = false, activeEngineAction = null) }
        }
    }

    // AI DIRECTOR ENGINE
    fun directSceneWithAi(scene: ScriptScene) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, activeEngineAction = "DIRECTOR_ENGINE") }
            val prompt = DirectorPrompt(
                sceneAction = scene.actionDescription,
                mood = scene.mood,
                sceneTone = _uiState.value.currentProject?.tone ?: "Cinematic"
            )
            val result = aiProviderManager.currentProvider.value.directScene(prompt)
            result.onSuccess { dir ->
                val updated = scene.copy(
                    cameraAngle = dir.recommendedCameraAngle,
                    cameraMotion = dir.cameraMovement,
                    lightingStyle = dir.lightingSetup,
                    visualPrompt = dir.visualPromptForImage,
                    audioSfxNotes = dir.soundDesignNotes
                )
                repository.updateScene(updated)
                _uiState.update { it.copy(selectedScene = updated) }
                showNotification(if (_uiState.value.language == StudioLanguage.FA) "کارگردانی هوشمند و طراحی نما انجام شد" else "AI Director shot design applied")
            }.onFailure {
                showNotification("Error: ${it.localizedMessage}")
            }
            _uiState.update { it.copy(isGenerating = false, activeEngineAction = null) }
        }
    }

    // AI CHARACTER ENGINE
    fun generateAiCharacter(role: String, archetype: String) {
        viewModelScope.launch {
            val proj = _uiState.value.currentProject ?: return@launch
            _uiState.update { it.copy(isGenerating = true, activeEngineAction = "CHARACTER_ENGINE") }
            val lang = if (_uiState.value.language == StudioLanguage.FA) "fa" else "en"
            val prompt = CharacterPrompt(
                role = role,
                archetypes = archetype,
                storyContext = proj.synopsis,
                language = lang
            )
            val result = aiProviderManager.currentProvider.value.generateCharacter(prompt)
            result.onSuccess { charRes ->
                val newChar = StoryCharacter(
                    projectId = proj.id,
                    name = charRes.nameEn,
                    nameFa = charRes.nameFa,
                    role = role,
                    gender = if (role == "AI Companion") "AI / Non-binary" else "Male",
                    age = "35",
                    visualAppearance = charRes.visualAppearance,
                    wardrobeStyle = charRes.wardrobe,
                    personalityTraits = charRes.personality,
                    voiceTone = charRes.voiceTone,
                    continuityPrompt = charRes.continuityKey,
                    avatarColorHex = "#E5C158"
                )
                repository.insertCharacter(newChar)
                showNotification(if (_uiState.value.language == StudioLanguage.FA) "شخصیت جدید با هویت پایدار خلق شد" else "New character created")
            }
            _uiState.update { it.copy(isGenerating = false, activeEngineAction = null) }
        }
    }

    // AUDIO ENGINE - TTS PLAYBACK
    fun playAudio(text: String) {
        ttsManager.speak(text)
    }

    fun stopAudio() {
        ttsManager.stop()
    }

    // SOCIAL CONTENT ENGINE
    fun generateSocialPackage(platform: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val proj = _uiState.value.currentProject ?: return@launch
            _uiState.update { it.copy(isGenerating = true, activeEngineAction = "SOCIAL_ENGINE") }
            val prompt = SocialPrompt(
                projectTitle = proj.titleFa.ifBlank { proj.title },
                synopsis = proj.synopsis,
                platform = platform
            )
            val result = aiProviderManager.currentProvider.value.generateSocialContent(prompt)
            result.onSuccess { social ->
                val fullText = "${social.headline}\n\n${social.hook}\n\n${social.captionOrScript}\n\n${social.tags.joinToString(" ")}"
                onResult(fullText)
                repository.insertMediaAsset(
                    MediaAsset(
                        projectId = proj.id,
                        type = "SOCIAL_CONTENT",
                        title = "$platform Script for ${proj.title}",
                        promptUsed = social.hook,
                        metadataInfo = "Tags: ${social.tags.size}"
                    )
                )
                showNotification(if (_uiState.value.language == StudioLanguage.FA) "محتوای سوشال مدیا آماده شد" else "Social content generated")
            }
            _uiState.update { it.copy(isGenerating = false, activeEngineAction = null) }
        }
    }

    // CRUD SCENE
    fun saveScene(scene: ScriptScene) {
        viewModelScope.launch {
            if (scene.id == 0L) {
                repository.insertScene(scene)
            } else {
                repository.updateScene(scene)
            }
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "صحنه ذخیره شد" else "Scene saved")
        }
    }

    fun deleteScene(scene: ScriptScene) {
        viewModelScope.launch {
            repository.deleteScene(scene)
            if (_uiState.value.selectedScene?.id == scene.id) {
                _uiState.update { it.copy(selectedScene = null) }
            }
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "صحنه حذف شد" else "Scene deleted")
        }
    }

    // CRUD CHARACTER
    fun saveCharacter(character: StoryCharacter) {
        viewModelScope.launch {
            if (character.id == 0L) {
                repository.insertCharacter(character)
            } else {
                repository.updateCharacter(character)
            }
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "شخصیت ذخیره شد" else "Character saved")
        }
    }

    fun deleteCharacter(character: StoryCharacter) {
        viewModelScope.launch {
            repository.deleteCharacter(character)
            if (_uiState.value.selectedCharacter?.id == character.id) {
                _uiState.update { it.copy(selectedCharacter = null) }
            }
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "شخصیت حذف شد" else "Character deleted")
        }
    }

    fun exportScreenplayText(): String {
        val proj = _uiState.value.currentProject ?: return ""
        val scenes = _uiState.value.scenes
        return repository.exportScreenplayText(proj, scenes)
    }

    fun exportProjectJson(): String {
        val proj = _uiState.value.currentProject ?: return ""
        val scenes = _uiState.value.scenes
        val chars = _uiState.value.characters
        return repository.exportProjectJson(proj, scenes, chars)
    }

    fun exportSrtSubtitles(): String {
        return mediaFileManager.generateSrtSubtitles(_uiState.value.scenes)
    }

    fun exportShotListDocument(): String {
        val proj = _uiState.value.currentProject ?: return ""
        return mediaFileManager.generateShotListDocument(proj, _uiState.value.shots)
    }

    // MULTIMEDIA: VIDEO ENGINE (EXECUTION COMMAND 04)
    fun requestSceneVideo(scene: ScriptScene) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, activeEngineAction = "VIDEO_ENGINE") }
            val res = videoEngine.requestSceneVideo(scene, "16:9", scene.estimatedSeconds)
            res.onSuccess { jobId ->
                showNotification(if (_uiState.value.language == StudioLanguage.FA) "سفارش تولید ویدئو ثبت شد (Job #$jobId)" else "Video generation job queued (#$jobId)")
            }.onFailure {
                showNotification("Error: ${it.localizedMessage}")
            }
            _uiState.update { it.copy(isGenerating = false, activeEngineAction = null) }
        }
    }

    // MULTIMEDIA: AUDIO FILE WAV SYNTHESIS (EXECUTION COMMAND 04)
    fun synthesizeAudioWavFile(text: String, scene: ScriptScene) {
        val outputFile = File(
            mediaFileManager.saveSrtFile(scene.heading, "").parentFile,
            "scene_${scene.sceneNumber}_voiceover.wav"
        )
        val success = ttsManager.synthesizeToFile(text, outputFile)
        if (success) {
            viewModelScope.launch {
                repository.insertMediaAsset(
                    MediaAsset(
                        projectId = scene.projectId,
                        sceneId = scene.id,
                        type = "AUDIO_WAV",
                        title = "تراک صوتی صحنه ${scene.sceneNumber}",
                        promptUsed = text.take(60),
                        filePath = outputFile.absolutePath,
                        metadataInfo = "WAV 48kHz Mono"
                    )
                )
                showNotification(if (_uiState.value.language == StudioLanguage.FA) "فایل صوتی WAV روی حافظه دستگاه ذخیره شد" else "Audio WAV file synthesized and saved")
            }
        }
    }

    // AI DIRECTOR: BREAK SCENE INTO SHOTS (EXECUTION COMMAND 03)
    fun breakSceneIntoShots(scene: ScriptScene) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, activeEngineAction = "SHOT_BREAKDOWN") }
            val newShots = listOf(
                StoryboardShot(
                    projectId = scene.projectId,
                    sceneId = scene.id,
                    shotNumber = 1,
                    orderIndex = 1,
                    shotSize = "Wide Establishing",
                    cameraAngle = "Low-Angle Hero",
                    cameraMovement = "Slow Dolly Push In",
                    focalLength = "24mm Prime",
                    lighting = scene.lightingStyle,
                    locationSet = scene.heading,
                    characterAction = scene.actionDescription.take(80),
                    dialogue = "",
                    durationSeconds = scene.estimatedSeconds / 3 + 1,
                    transition = "Fade In",
                    visualPrompt = scene.visualPrompt,
                    isCompleted = true
                ),
                StoryboardShot(
                    projectId = scene.projectId,
                    sceneId = scene.id,
                    shotNumber = 2,
                    orderIndex = 2,
                    shotSize = "Medium Close-Up",
                    cameraAngle = scene.cameraAngle,
                    cameraMovement = scene.cameraMotion,
                    focalLength = "50mm Prime",
                    lighting = "Key & Rim Light",
                    locationSet = scene.heading,
                    characterAction = "Character delivers pivotal dialogue",
                    dialogue = scene.dialogueText.take(100),
                    durationSeconds = scene.estimatedSeconds / 3 + 2,
                    transition = "Cut",
                    visualPrompt = "Medium shot, ${scene.cameraAngle}, ${scene.lightingStyle}, 35mm film still",
                    isCompleted = true
                ),
                StoryboardShot(
                    projectId = scene.projectId,
                    sceneId = scene.id,
                    shotNumber = 3,
                    orderIndex = 3,
                    shotSize = "Extreme Close-Up",
                    cameraAngle = "Dutch Angle",
                    cameraMovement = "Static Focus",
                    focalLength = "85mm Macro",
                    lighting = "Specular Gold Highlight",
                    locationSet = scene.heading,
                    characterAction = "Subtle reaction and emotional intensity",
                    dialogue = "",
                    durationSeconds = scene.estimatedSeconds / 3 + 1,
                    transition = "Cut",
                    visualPrompt = "Extreme close-up on eyes, emotional intensity, anamorphic lens flare",
                    isCompleted = false
                )
            )
            newShots.forEach { repository.insertShot(it) }
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "صحنه به شات‌های کارگردانی تقطیع شد" else "Scene broken down into shots")
            _uiState.update { it.copy(isGenerating = false, activeEngineAction = null) }
        }
    }

    fun addShot(shot: StoryboardShot) {
        viewModelScope.launch {
            repository.insertShot(shot)
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "شات جدید اضافه شد" else "Shot added")
        }
    }

    fun deleteShot(shot: StoryboardShot) {
        viewModelScope.launch {
            repository.deleteShot(shot)
            showNotification(if (_uiState.value.language == StudioLanguage.FA) "شات حذف شد" else "Shot deleted")
        }
    }

    // AUTONOMOUS SOFTWARE ENGINEER (EXECUTION COMMAND 06)
    fun setEngineerRole(role: com.example.ai.engineer.AccessRole) {
        _uiState.update { it.copy(engineerRole = role) }
    }

    fun runAutonomousEngineeringTask(
        targetPath: String,
        prompt: String,
        injectedBuggyOrUnsafeCode: String? = null,
        isCoreMod: Boolean = false
    ) {
        viewModelScope.launch {
            val role = _uiState.value.engineerRole
            val token = when (role) {
                com.example.ai.engineer.AccessRole.MASTER -> "SRV-MASTER-AFRINA-01"
                com.example.ai.engineer.AccessRole.CLONE -> "SRV-CLONE-01"
                com.example.ai.engineer.AccessRole.DEVELOPER -> "SRV-DEV-PLUGIN-01"
            }
            val orchestrator = com.example.ai.core.AfrinaAiCore.AutonomousEngineer.orchestrator
            val request = com.example.ai.engineer.EngineeringRequest(
                appId = "com.afrina.creativestudio",
                requesterRole = role,
                serverAuthToken = token,
                targetFilePath = targetPath,
                prompt = prompt,
                isCoreModification = isCoreMod,
                injectedCodeForSandboxTest = injectedBuggyOrUnsafeCode
            )
            val report = orchestrator.executeDevelopmentCycle(request, autoApproveIfMaster = false)
            _uiState.update {
                it.copy(
                    engineerReport = report,
                    engineerAuditLogs = orchestrator.getAuditLogs().reversed(),
                    engineerVersions = orchestrator.getVersionHistory("com.afrina.creativestudio").reversed()
                )
            }
            showNotification(report.summary)
        }
    }

    fun approveEngineerChange(requestId: String) {
        val role = _uiState.value.engineerRole
        val token = if (role == com.example.ai.engineer.AccessRole.MASTER) "SRV-MASTER-AFRINA-01" else "UNAUTHORIZED"
        val orchestrator = com.example.ai.core.AfrinaAiCore.AutonomousEngineer.orchestrator
        val res = orchestrator.approvePendingChange(requestId, role, token)
        res.onSuccess { updated ->
            _uiState.update {
                it.copy(
                    engineerReport = updated,
                    engineerAuditLogs = orchestrator.getAuditLogs().reversed(),
                    engineerVersions = orchestrator.getVersionHistory("com.afrina.creativestudio").reversed()
                )
            }
            showNotification(updated.summary)
        }.onFailure { err ->
            showNotification(err.message ?: "Approval denied")
        }
    }

    fun rollbackEngineerVersion() {
        val role = _uiState.value.engineerRole
        val token = if (role == com.example.ai.engineer.AccessRole.MASTER) "SRV-MASTER-AFRINA-01" else "UNAUTHORIZED"
        val orchestrator = com.example.ai.core.AfrinaAiCore.AutonomousEngineer.orchestrator
        val res = orchestrator.rollbackLastChange("com.afrina.creativestudio", role, token)
        res.onSuccess { snap ->
            _uiState.update {
                it.copy(
                    engineerAuditLogs = orchestrator.getAuditLogs().reversed(),
                    engineerVersions = orchestrator.getVersionHistory("com.afrina.creativestudio").reversed()
                )
            }
            showNotification("Rolled back to ${snap.versionId}")
        }.onFailure { err ->
            showNotification(err.message ?: "Rollback failed")
        }
    }

    fun abortEngineerOperation() {
        val orchestrator = com.example.ai.core.AfrinaAiCore.AutonomousEngineer.orchestrator
        orchestrator.abortCurrentOperation(_uiState.value.engineerRole)
        _uiState.update {
            it.copy(engineerAuditLogs = orchestrator.getAuditLogs().reversed())
        }
        showNotification(if (_uiState.value.language == StudioLanguage.FA) "عملیات مهندس هوشمند فوراً متوقف شد" else "Autonomous operation aborted")
    }

    fun showNotification(msg: String) {
        _uiState.update { it.copy(notificationMessage = msg) }
    }

    fun dismissNotification() {
        _uiState.update { it.copy(notificationMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}

class StudioViewModelFactory(
    private val repository: StudioRepository,
    private val aiProviderManager: AiProviderManager,
    private val ttsManager: StudioTtsManager,
    private val mediaFileManager: MediaFileManager,
    private val videoEngine: VideoEngine
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StudioViewModel(repository, aiProviderManager, ttsManager, mediaFileManager, videoEngine) as T
    }
}
