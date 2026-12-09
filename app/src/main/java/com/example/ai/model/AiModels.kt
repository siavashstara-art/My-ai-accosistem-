package com.example.ai.model

enum class ConnectionStatus {
    ACTIVE_ONLINE,
    LOCAL_READY,
    STANDBY,
    REQUIRES_SETUP
}

data class StoryPrompt(
    val titleOrTopic: String,
    val genre: String,
    val tone: String,
    val language: String = "fa", // "fa" or "en"
    val desiredFormat: String = "Feature Film"
)

data class StoryResult(
    val logline: String,
    val synopsis: String,
    val worldBuilding: String,
    val mainThemes: List<String>,
    val characterSuggestions: List<String>
)

data class ScriptPrompt(
    val sceneHeading: String,
    val context: String,
    val characters: List<String>,
    val dramaticGoal: String,
    val language: String = "fa"
)

data class ScriptResult(
    val heading: String,
    val actionLines: String,
    val dialogues: String,
    val subtext: String
)

data class DirectorPrompt(
    val sceneAction: String,
    val mood: String,
    val sceneTone: String
)

data class DirectorResult(
    val recommendedCameraAngle: String,
    val cameraMovement: String,
    val lightingSetup: String,
    val focalLengthLens: String,
    val colorGradingMood: String,
    val visualPromptForImage: String,
    val soundDesignNotes: String
)

data class CharacterPrompt(
    val role: String,
    val archetypes: String,
    val storyContext: String,
    val language: String = "fa"
)

data class CharacterResult(
    val nameEn: String,
    val nameFa: String,
    val visualAppearance: String,
    val wardrobe: String,
    val personality: String,
    val voiceTone: String,
    val continuityKey: String
)

data class VisualPromptRequest(
    val sceneDescription: String,
    val cameraAngle: String,
    val lighting: String,
    val style: String = "Cinematic 35mm Masterpiece"
)

data class VisualPromptResult(
    val generatedPrompt: String,
    val negativePrompt: String,
    val recommendedAspectRatio: String
)

data class SocialPrompt(
    val projectTitle: String,
    val synopsis: String,
    val platform: String // "Instagram", "YouTube", "TikTok"
)

data class SocialContentResult(
    val headline: String,
    val hook: String,
    val captionOrScript: String,
    val tags: List<String>,
    val callToAction: String
)
