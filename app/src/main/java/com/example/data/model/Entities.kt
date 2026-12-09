package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class StudioProject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val titleFa: String,
    val genre: String,
    val format: String,
    val logline: String = "",
    val synopsis: String = "",
    val worldBuilding: String = "",
    val tone: String = "Cinematic, High-Tension, Philosophical",
    val status: String = "In Progress", // Draft, Scripting, Directing, Storyboarding, Completed
    val targetPlatform: String = "Cinema / Streaming", // Cinema, YouTube, Instagram Reels, Short Film
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)

@Entity(tableName = "scenes")
data class ScriptScene(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sceneNumber: Int,
    val heading: String, // e.g. "INT. AFRINA LAB - NIGHT" / "داخلی. آزمایشگاه آفرینا - شب"
    val actionDescription: String,
    val dialogueText: String,
    val charactersInvolved: String,
    val mood: String = "Mysterious, High Tech",
    val cameraAngle: String = "Medium Close-Up",
    val cameraMotion: String = "Slow Push-In Dolly",
    val lightingStyle: String = "Chiaroscuro, Cold Blue & Gold Rim Light",
    val visualPrompt: String = "",
    val audioVoiceoverText: String = "",
    val audioSfxNotes: String = "Low atmospheric hum, subtle synthetic heartbeat",
    val estimatedSeconds: Int = 12,
    val isStoryboarded: Boolean = true
)

@Entity(tableName = "characters")
data class StoryCharacter(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val nameFa: String,
    val role: String, // Protagonist, Antagonist, Mentor, AI Companion
    val gender: String, // Female, Male, Non-binary, Synthet / AI
    val age: String,
    val visualAppearance: String,
    val wardrobeStyle: String,
    val personalityTraits: String,
    val voiceTone: String,
    val continuityPrompt: String,
    val avatarColorHex: String = "#E5C158"
)

@Entity(tableName = "media_assets")
data class MediaAsset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sceneId: Long? = null,
    val type: String, // "POSTER", "CONCEPT_ART", "STORYBOARD", "VOICEOVER", "VIDEO_PROMPT", "SUBTITLE"
    val title: String,
    val promptUsed: String,
    val provider: String = "Google Gemini Studio Engine",
    val status: String = "Ready",
    val metadataInfo: String = "",
    val filePath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "media_jobs")
data class MediaJob(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sceneId: Long? = null,
    val jobType: String, // "IMAGE", "VIDEO", "AUDIO_WAV", "SUBTITLE"
    val title: String,
    val provider: String,
    val prompt: String,
    val status: String, // "PENDING", "PROCESSING", "COMPLETED", "FAILED"
    val progress: Int = 0,
    val fileUri: String? = null,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "storyboard_shots")
data class StoryboardShot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sceneId: Long,
    val shotNumber: Int,
    val orderIndex: Int = 0,
    val shotSize: String = "Medium Shot",
    val cameraAngle: String = "Eye Level",
    val cameraMovement: String = "Static",
    val focalLength: String = "35mm Prime",
    val lighting: String = "Warm Key & Soft Fill",
    val locationSet: String = "Studio Interior",
    val characterAction: String = "",
    val dialogue: String = "",
    val durationSeconds: Int = 5,
    val transition: String = "Cut",
    val visualPrompt: String = "",
    val isCompleted: Boolean = false
)


