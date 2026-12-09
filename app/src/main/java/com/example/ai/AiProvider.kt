package com.example.ai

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

interface AiProvider {
    val id: String
    val displayName: String
    val displayNameFa: String
    val description: String
    val descriptionFa: String
    val status: ConnectionStatus

    suspend fun generateStory(prompt: StoryPrompt): Result<StoryResult>
    suspend fun generateScript(prompt: ScriptPrompt): Result<ScriptResult>
    suspend fun directScene(prompt: DirectorPrompt): Result<DirectorResult>
    suspend fun generateCharacter(prompt: CharacterPrompt): Result<CharacterResult>
    suspend fun craftVisualPrompt(prompt: VisualPromptRequest): Result<VisualPromptResult>
    suspend fun generateSocialContent(prompt: SocialPrompt): Result<SocialContentResult>
}
