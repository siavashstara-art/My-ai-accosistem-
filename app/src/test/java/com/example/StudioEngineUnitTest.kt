package com.example

import com.example.ai.StudioLocalAiEngine
import com.example.ai.model.CharacterPrompt
import com.example.ai.model.DirectorPrompt
import com.example.ai.model.ScriptPrompt
import com.example.ai.model.SocialPrompt
import com.example.ai.model.StoryPrompt
import com.example.data.model.ScriptScene
import com.example.data.model.StoryCharacter
import com.example.data.model.StudioProject
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioEngineUnitTest {

    private val engine = StudioLocalAiEngine()

    @Test
    fun testStoryEngineGenerationFarsi() = runBlocking {
        val prompt = StoryPrompt(
            titleOrTopic = "راز آفرینا",
            genre = "Sci-Fi",
            tone = "Cinematic Noir",
            language = "fa"
        )
        val result = engine.generateStory(prompt).getOrNull()

        assertNotNull(result)
        assertTrue(result!!.logline.isNotBlank())
        assertTrue(result.synopsis.isNotBlank())
        assertTrue(result.mainThemes.isNotEmpty())
    }

    @Test
    fun testScriptEngineGeneration() = runBlocking {
        val prompt = ScriptPrompt(
            sceneHeading = "INT. AFRINA LAB - NIGHT",
            context = "First meeting with AI consciousness",
            characters = listOf("Dr. Arya", "Afrina"),
            dramaticGoal = "Uncover hidden memories",
            language = "en"
        )
        val result = engine.generateScript(prompt).getOrNull()

        assertNotNull(result)
        assertEquals("INT. AFRINA LAB - NIGHT", result!!.heading)
        assertTrue(result.actionLines.isNotBlank())
        assertTrue(result.dialogues.contains("Dr. Arya"))
    }

    @Test
    fun testAiDirectorEngine() = runBlocking {
        val prompt = DirectorPrompt(
            sceneAction = "The scientist discovers the glowing holographic code.",
            mood = "High-Tension Mystery",
            sceneTone = "Cinematic"
        )
        val result = engine.directScene(prompt).getOrNull()

        assertNotNull(result)
        assertTrue(result!!.recommendedCameraAngle.isNotBlank())
        assertTrue(result.cameraMovement.isNotBlank())
        assertTrue(result.visualPromptForImage.contains("Cinematic film still"))
    }

    @Test
    fun testCharacterEngine() = runBlocking {
        val prompt = CharacterPrompt(
            role = "Protagonist",
            archetypes = "Visionary",
            storyContext = "Sci-fi studio production",
            language = "fa"
        )
        val result = engine.generateCharacter(prompt).getOrNull()

        assertNotNull(result)
        assertTrue(result!!.nameFa.isNotBlank())
        assertTrue(result.continuityKey.isNotBlank())
    }

    @Test
    fun testSocialContentEngine() = runBlocking {
        val prompt = SocialPrompt(
            projectTitle = "The Secret of Afrina",
            synopsis = "A journey of artificial and human consciousness.",
            platform = "Instagram"
        )
        val result = engine.generateSocialContent(prompt).getOrNull()

        assertNotNull(result)
        assertTrue(result!!.headline.contains("The Secret of Afrina"))
        assertTrue(result.tags.isNotEmpty())
    }
}
