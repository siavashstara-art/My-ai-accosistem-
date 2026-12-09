package com.example

import com.example.ai.core.AfrinaAiCore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AfrinaAiCoreUnitTest {

    @Test
    fun testCoreVersionAndEcosystem() {
        assertEquals("1.0.0-PROD", AfrinaAiCore.CORE_VERSION)
        assertEquals("AFRINA_AI_ECOSYSTEM", AfrinaAiCore.ECOSYSTEM_ID)
    }

    @Test
    fun testConversationEngineFormatting() {
        val dialogue = AfrinaAiCore.ConversationEngine.formatScreenplayDialogue(
            characterName = "Dr. Arya",
            dialogueText = "We are observing human imagination.",
            parenthetical = "thoughtfully"
        )
        assertTrue(dialogue.contains("DR. ARYA:"))
        assertTrue(dialogue.contains("(thoughtfully)"))
        assertTrue(dialogue.contains("We are observing human imagination."))
    }

    @Test
    fun testPromptManagementAssembly() {
        val result = AfrinaAiCore.PromptManagement.assembleVisualPrompt(
            sceneAction = "Scientist stands before gold holographic core",
            angle = "Low-Angle Hero",
            lighting = "Chiaroscuro Noir",
            lens = "35mm Prime"
        )
        assertTrue(result.generatedPrompt.contains("Low-Angle Hero"))
        assertTrue(result.generatedPrompt.contains("Chiaroscuro Noir"))
        assertTrue(result.negativePrompt.isNotBlank())
        assertEquals("16:9", result.recommendedAspectRatio)
    }

    @Test
    fun testSpeechAudioCleaning() {
        val rawDialogue = "Dr. Arya: (whispers) The secret is here.\nAfrina: We are awake."
        val cleaned = AfrinaAiCore.SpeechAudioAdapter.cleanVoiceoverScript(rawDialogue)
        assertTrue(!cleaned.contains("("))
        assertTrue(!cleaned.contains(":"))
    }

    @Test
    fun testImageAndVideoPayloads() {
        val imgPayload = AfrinaAiCore.ImageGenerationAdapter.buildDiffusionPayload("Poster art", "2:3")
        assertEquals("Poster art", imgPayload["prompt"])
        assertEquals("2:3", imgPayload["aspect_ratio"])

        val vidPayload = AfrinaAiCore.VideoGenerationAdapter.buildVideoSequencePayload(1, "Slow Dolly", 15, "Cinematic shot")
        assertEquals(1, vidPayload["scene_number"])
        assertEquals(15, vidPayload["duration_sec"])
    }

    @Test
    fun testUsageAndCostTracking() {
        AfrinaAiCore.UsageCostManager.trackTokens(100)
        val metrics = AfrinaAiCore.UsageCostManager.getUsageMetrics()
        val tokens = metrics["estimated_tokens"] as Long
        assertTrue(tokens > 0)
        assertEquals(0.00, metrics["cost_usd"])
    }
}
