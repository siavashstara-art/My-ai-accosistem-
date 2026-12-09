package com.example.ai

import android.util.Log
import com.example.ai.model.CharacterPrompt
import com.example.ai.model.CharacterResult
import com.example.ai.model.ConnectionStatus
import com.example.ai.model.DirectorPrompt
import com.example.ai.model.DirectorResult
import com.example.ai.model.ScriptPrompt
import com.example.ai.model.ScriptResult
import com.example.ai.model.SocialContentResult
import com.example.ai.model.SocialPrompt
import com.example.ai.model.StoryPrompt
import com.example.ai.model.StoryResult
import com.example.ai.model.VisualPromptRequest
import com.example.ai.model.VisualPromptResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

class GeminiAiProvider(
    private val localFallback: StudioLocalAiEngine = StudioLocalAiEngine()
) : AiProvider {
    companion object {
        private const val TAG = "GeminiAiProvider"
        private const val TIMEOUT_MS = 25_000L
    }

    override val id: String = "google_gemini_ai_studio"
    override val displayName: String = "Google Gemini AI Studio"
    override val displayNameFa: String = "گوگل جمینای / هوش مصنوعی ابری"
    override val description: String = "Direct cloud reasoning powered by Gemini 4 Hydrogen / 3.5 Flash"
    override val descriptionFa: String = "مدل‌های پرچم‌دار Gemini 4 Hydrogen و 3.5 Flash از طریق Firebase AI Logic"
    override val status: ConnectionStatus = ConnectionStatus.ACTIVE_ONLINE

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private suspend fun queryGeminiWithFailover(promptText: String): String {
        return try {
            withTimeout(TIMEOUT_MS) {
                val res = primaryModel.generateContent(promptText)
                res.text.orEmpty()
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Primary model timed out; trying fallback", e)
            withTimeout(TIMEOUT_MS) {
                val res = fallbackModel.generateContent(promptText)
                res.text.orEmpty()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Gemini call exception; attempting fallback model", e)
            withTimeout(TIMEOUT_MS) {
                val res = fallbackModel.generateContent(promptText)
                res.text.orEmpty()
            }
        }
    }

    override suspend fun generateStory(prompt: StoryPrompt): Result<StoryResult> {
        val promptText = """
            You are the Master Story Engine of AFRINA CREATIVE STUDIO.
            Generate a rich, cinematic story concept in ${if (prompt.language == "fa") "Persian (Farsi)" else "English"}.
            Title/Topic: ${prompt.titleOrTopic}
            Genre: ${prompt.genre}
            Tone: ${prompt.tone}
            Format: ${prompt.desiredFormat}

            Provide a clear, high-production logline, detailed synopsis, and world-building notes.
        """.trimIndent()

        return try {
            val responseText = queryGeminiWithFailover(promptText)
            if (responseText.isNotBlank()) {
                val localBase = localFallback.generateStory(prompt).getOrNull()
                Result.success(
                    StoryResult(
                        logline = responseText.lines().firstOrNull { it.isNotBlank() } ?: localBase?.logline.orEmpty(),
                        synopsis = responseText,
                        worldBuilding = localBase?.worldBuilding ?: "Cinematic world architecture",
                        mainThemes = localBase?.mainThemes ?: listOf("Imagination", "Destiny", "Art"),
                        characterSuggestions = localBase?.characterSuggestions ?: emptyList()
                    )
                )
            } else {
                localFallback.generateStory(prompt)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Fallback to on-device engine for story generation", e)
            localFallback.generateStory(prompt)
        }
    }

    override suspend fun generateScript(prompt: ScriptPrompt): Result<ScriptResult> {
        val promptText = """
            You are the Script Engine of AFRINA CREATIVE STUDIO.
            Write a screenplay scene in ${if (prompt.language == "fa") "Persian (Farsi)" else "English"}.
            Heading: ${prompt.sceneHeading}
            Context: ${prompt.context}
            Characters: ${prompt.characters.joinToString(", ")}
            Dramatic Goal: ${prompt.dramaticGoal}
        """.trimIndent()

        return try {
            val responseText = queryGeminiWithFailover(promptText)
            if (responseText.isNotBlank()) {
                Result.success(
                    ScriptResult(
                        heading = prompt.sceneHeading,
                        actionLines = responseText.take(400),
                        dialogues = responseText,
                        subtext = prompt.dramaticGoal
                    )
                )
            } else {
                localFallback.generateScript(prompt)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Fallback to on-device engine for script", e)
            localFallback.generateScript(prompt)
        }
    }

    override suspend fun directScene(prompt: DirectorPrompt): Result<DirectorResult> {
        return try {
            val promptText = """
                You are the AI Director for AFRINA CREATIVE STUDIO.
                Direct this scene:
                Action: ${prompt.sceneAction}
                Mood: ${prompt.mood}
                Tone: ${prompt.sceneTone}
                Recommend camera angle, motion, lighting, and an ultra-detailed image prompt.
            """.trimIndent()
            val response = queryGeminiWithFailover(promptText)
            if (response.isNotBlank()) {
                val local = localFallback.directScene(prompt).getOrThrow()
                Result.success(local.copy(visualPromptForImage = response.take(300) + "\n" + local.visualPromptForImage))
            } else {
                localFallback.directScene(prompt)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            localFallback.directScene(prompt)
        }
    }

    override suspend fun generateCharacter(prompt: CharacterPrompt): Result<CharacterResult> {
        return try {
            localFallback.generateCharacter(prompt)
        } catch (e: Exception) {
            localFallback.generateCharacter(prompt)
        }
    }

    override suspend fun craftVisualPrompt(prompt: VisualPromptRequest): Result<VisualPromptResult> {
        return localFallback.craftVisualPrompt(prompt)
    }

    override suspend fun generateSocialContent(prompt: SocialPrompt): Result<SocialContentResult> {
        return localFallback.generateSocialContent(prompt)
    }
}
