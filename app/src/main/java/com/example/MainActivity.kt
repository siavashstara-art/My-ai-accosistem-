package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider
import com.example.ai.AiProviderManager
import com.example.ai.core.configureAppCheck
import com.example.data.db.StudioDatabase
import com.example.data.repository.StudioRepository
import com.example.media.StudioTtsManager
import com.example.ui.components.NewProjectDialog
import com.example.ui.components.ProjectSelectorDialog
import com.example.ui.components.StudioBottomBar
import com.example.ui.components.StudioHeader
import com.example.ui.screens.CharacterScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectorScreen
import com.example.ui.screens.ProductionExportScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoryboardScreen
import com.example.ui.screens.StoryScriptScreen
import com.example.ui.state.StudioLanguage
import com.example.ui.state.StudioTab
import com.example.ui.theme.AfrinaStudioTheme
import com.example.ui.theme.StudioBlack
import com.example.ui.viewmodel.StudioViewModel
import com.example.ui.viewmodel.StudioViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: StudioViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check configuration with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Edge-to-edge support
        enableEdgeToEdge()

        // STEP 3: Initialize Studio Infrastructure
        val database = StudioDatabase.getInstance(applicationContext)
        val repository = StudioRepository(
            projectDao = database.projectDao(),
            sceneDao = database.sceneDao(),
            characterDao = database.characterDao(),
            mediaAssetDao = database.mediaAssetDao(),
            mediaJobDao = database.mediaJobDao(),
            storyboardShotDao = database.storyboardShotDao()
        )
        val aiProviderManager = AiProviderManager()
        val ttsManager = StudioTtsManager(applicationContext)
        val mediaFileManager = com.example.media.MediaFileManager(applicationContext)
        val videoEngine = com.example.media.VideoEngine(database.mediaJobDao())
        val factory = StudioViewModelFactory(repository, aiProviderManager, ttsManager, mediaFileManager, videoEngine)
        viewModel = ViewModelProvider(this, factory)[StudioViewModel::class.java]

        setContent {
            AfrinaStudioTheme(darkTheme = true) {
                val uiState by viewModel.uiState.collectAsState()
                val isSpeaking by viewModel.isSpeaking.collectAsState()

                // Support Full Persian RTL and English LTR
                val layoutDirection = if (uiState.language == StudioLanguage.FA) {
                    LayoutDirection.Rtl
                } else {
                    LayoutDirection.Ltr
                }

                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    StudioMainContent(
                        viewModel = viewModel,
                        uiState = uiState,
                        isSpeaking = isSpeaking
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioMainContent(
    viewModel: StudioViewModel,
    uiState: com.example.ui.state.StudioUiState,
    isSpeaking: Boolean
) {
    var showSplash by remember { mutableStateOf(true) }
    var showProjectPicker by remember { mutableStateOf(false) }
    var showNewProjectDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Surface notifications via snackbar
    LaunchedEffect(uiState.notificationMessage) {
        val msg = uiState.notificationMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissNotification()
        }
    }

    // Handle Back Press to return to Dashboard from secondary tabs
    BackHandler(enabled = !showSplash && uiState.activeTab != StudioTab.DASHBOARD) {
        viewModel.selectTab(StudioTab.DASHBOARD)
    }

    if (showSplash) {
        SplashScreen(
            language = uiState.language,
            onEnterStudio = { showSplash = false }
        )
    } else {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                StudioHeader(
                    currentProjectTitle = if (uiState.language == StudioLanguage.FA) {
                        uiState.currentProject?.titleFa?.ifBlank { uiState.currentProject?.title.orEmpty() } ?: "استودیو آفرینا"
                    } else {
                        uiState.currentProject?.title ?: "Afrina Studio"
                    },
                    currentProjectFormat = uiState.currentProject?.format ?: "Cinema / سینمایی",
                    language = uiState.language,
                    activeProviderName = if (uiState.language == StudioLanguage.FA) {
                        uiState.availableProviders.firstOrNull { it.id == uiState.activeProviderId }?.displayNameFa ?: "موتور آفرینا"
                    } else {
                        uiState.availableProviders.firstOrNull { it.id == uiState.activeProviderId }?.displayName ?: "Afrina Engine"
                    },
                    isSpeaking = isSpeaking,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onOpenProjectPicker = { showProjectPicker = true },
                    onStopAudio = { viewModel.stopAudio() }
                )
            },
            bottomBar = {
                StudioBottomBar(
                    currentTab = uiState.activeTab,
                    language = uiState.language,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            },
            containerColor = StudioBlack
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioBlack)
                    .padding(innerPadding)
            ) {
                when (uiState.activeTab) {
                    StudioTab.DASHBOARD -> DashboardScreen(
                        uiState = uiState,
                        onNavigateTab = { viewModel.selectTab(it) },
                        onOpenNewProject = { showNewProjectDialog = true },
                        onSelectProvider = { viewModel.selectProvider(it) },
                        onPlayAudio = { viewModel.playAudio(it) }
                    )
                    StudioTab.STORY_SCRIPT -> StoryScriptScreen(
                        uiState = uiState,
                        onGenerateStory = { topic, genre, tone ->
                            viewModel.generateAiStory(topic, genre, tone)
                        },
                        onSaveProjectDetails = { title, logline, synopsis, world ->
                            viewModel.updateProjectDetails(title, logline, synopsis, world)
                        },
                        onGenerateScriptScene = { heading, goal ->
                            viewModel.generateAiScriptScene(heading, goal)
                        },
                        onSaveScene = { viewModel.saveScene(it) },
                        onDeleteScene = { viewModel.deleteScene(it) },
                        onSelectSceneToDirect = {
                            viewModel.selectScene(it)
                            viewModel.selectTab(StudioTab.DIRECTOR)
                        },
                        onPlayAudio = { viewModel.playAudio(it) }
                    )
                    StudioTab.DIRECTOR -> DirectorScreen(
                        uiState = uiState,
                        onDirectScene = { viewModel.directSceneWithAi(it) },
                        onSaveScene = { viewModel.saveScene(it) },
                        onPlayAudio = { viewModel.playAudio(it) },
                        onBreakSceneIntoShots = { viewModel.breakSceneIntoShots(it) }
                    )
                    StudioTab.STORYBOARD -> StoryboardScreen(
                        uiState = uiState,
                        onNavigateToDirector = {
                            viewModel.selectScene(it)
                            viewModel.selectTab(StudioTab.DIRECTOR)
                        },
                        onPlayAudio = { viewModel.playAudio(it) }
                    )
                    StudioTab.CHARACTERS -> CharacterScreen(
                        uiState = uiState,
                        onGenerateAiCharacter = { role, arch ->
                            viewModel.generateAiCharacter(role, arch)
                        },
                        onSaveCharacter = { viewModel.saveCharacter(it) },
                        onDeleteCharacter = { viewModel.deleteCharacter(it) },
                        onPlayAudio = { viewModel.playAudio(it) }
                    )
                    StudioTab.PRODUCTION_EXPORT -> ProductionExportScreen(
                        uiState = uiState,
                        onGenerateSocial = { platform, callback ->
                            viewModel.generateSocialPackage(platform, callback)
                        },
                        onPlayAudio = { viewModel.playAudio(it) },
                        onStopAudio = { viewModel.stopAudio() },
                        onExportScreenplay = { viewModel.exportScreenplayText() },
                        onExportJson = { viewModel.exportProjectJson() },
                        onShowToast = { viewModel.showNotification(it) },
                        onSelectEngineerRole = { viewModel.setEngineerRole(it) },
                        onRunEngineerTask = { path, prompt, injected, isCore ->
                            viewModel.runAutonomousEngineeringTask(path, prompt, injected, isCore)
                        },
                        onApproveEngineerChange = { viewModel.approveEngineerChange(it) },
                        onRollbackEngineer = { viewModel.rollbackEngineerVersion() },
                        onAbortEngineer = { viewModel.abortEngineerOperation() }
                    )
                }
            }
        }

        // Modals
        if (showProjectPicker) {
            ProjectSelectorDialog(
                projects = uiState.projects,
                selectedId = uiState.selectedProjectId,
                language = uiState.language,
                onSelectProject = { viewModel.selectProject(it) },
                onOpenNewProjectDialog = { showNewProjectDialog = true },
                onDismiss = { showProjectPicker = false }
            )
        }

        if (showNewProjectDialog) {
            NewProjectDialog(
                language = uiState.language,
                onCreateProject = { title, titleFa, genre, format ->
                    viewModel.createNewProject(title, titleFa, genre, format)
                },
                onDismiss = { showNewProjectDialog = false }
            )
        }
    }
}
