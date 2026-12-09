package com.example

import com.example.data.model.ScriptScene
import com.example.data.model.StoryboardShot
import com.example.data.model.StudioProject
import com.example.media.MediaFileManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MultimediaPipelineUnitTest {

    @Test
    fun testSrtSubtitleGeneration() {
        val context = RuntimeEnvironment.getApplication()
        val mediaFileManager = MediaFileManager(context)

        val scenes = listOf(
            ScriptScene(
                id = 1L,
                projectId = 1L,
                sceneNumber = 1,
                heading = "INT. LAB - NIGHT",
                actionDescription = "Arya looks at the core",
                dialogueText = "آریا: این فقط یک رویا نیست.",
                charactersInvolved = "Arya",
                estimatedSeconds = 10
            ),
            ScriptScene(
                id = 2L,
                projectId = 1L,
                sceneNumber = 2,
                heading = "EXT. ROOFTOP - DAWN",
                actionDescription = "Sohrab smiles",
                dialogueText = "سهراب: سینما هنوز زنده است.",
                charactersInvolved = "Sohrab",
                estimatedSeconds = 15
            )
        )

        val srt = mediaFileManager.generateSrtSubtitles(scenes)
        assertNotNull(srt)
        assertTrue(srt.contains("1\n00:00:00,000 --> 00:00:10,000"))
        assertTrue(srt.contains("2\n00:00:10,000 --> 00:00:25,000"))
        assertTrue(srt.contains("این فقط یک رویا نیست."))
        assertTrue(srt.contains("سینما هنوز زنده است."))
    }

    @Test
    fun testShotListDocumentGeneration() {
        val context = RuntimeEnvironment.getApplication()
        val mediaFileManager = MediaFileManager(context)

        val project = StudioProject(
            id = 1L,
            title = "The Secret of Afrina",
            titleFa = "راز آفرینا",
            genre = "Sci-Fi",
            format = "Cinema Feature"
        )

        val shots = listOf(
            StoryboardShot(
                id = 1L,
                projectId = 1L,
                sceneId = 1L,
                shotNumber = 1,
                orderIndex = 1,
                shotSize = "Wide Establishing",
                cameraAngle = "Low-Angle Hero",
                cameraMovement = "Slow Dolly Push In",
                focalLength = "24mm Prime",
                lighting = "Chiaroscuro Noir",
                locationSet = "Neural Lab",
                characterAction = "Dr. Arya stands before hologram",
                dialogue = "Are you dreaming, Afrina?",
                durationSeconds = 6,
                visualPrompt = "Cinematic film still, 24mm anamorphic",
                isCompleted = true
            )
        )

        val shotListDoc = mediaFileManager.generateShotListDocument(project, shots)
        assertTrue(shotListDoc.contains("AFRINA CREATIVE STUDIO — CINEMATOGRAPHY SHOT LIST"))
        assertTrue(shotListDoc.contains("SHOT #1 [Order: 1] — WIDE ESTABLISHING"))
        assertTrue(shotListDoc.contains("Low-Angle Hero | Movement: Slow Dolly Push In"))
        assertTrue(shotListDoc.contains("Are you dreaming, Afrina?"))
    }
}
